package com.car_rental_app.rentals.services;

import com.car_rental_app.cars.entities.Car;
import com.car_rental_app.cars.repository.CarRepository;
import com.car_rental_app.cars.service.CarService;
import com.car_rental_app.exceptions.ResourceNotFoundException;
import com.car_rental_app.rentalBranches.entities.RentalBranch;
import com.car_rental_app.rentalBranches.repositories.RentalBranchRepository;
import com.car_rental_app.rentalBranches.service.RentalBranchService;
import com.car_rental_app.rentals.additionalFees.repositories.AdditionalFeeRepository;
import com.car_rental_app.rentals.additionalFees.entities.AdditionalFee;
import com.car_rental_app.rentals.additionalFees.dtos.AdditionalFeeDto;
import com.car_rental_app.rentals.dtos.RentalDto;
import com.car_rental_app.rentals.dtos.TotalPriceWithAdditionalFeesDto;
import com.car_rental_app.rentals.entities.Rental;
import com.car_rental_app.rentals.additionalFees.payloads.AdditionalFeePayload;
import com.car_rental_app.rentals.payloads.RentalPayload;
import com.car_rental_app.rentals.repository.RentalRepository;
import com.car_rental_app.users.clients.entities.Client;
import com.car_rental_app.users.clients.repository.ClientRepository;
import com.car_rental_app.users.clients.service.ClientService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

@Service
public class RentalService
    implements IRentalService {

    private final RentalRepository rentalRepository;
    private final ClientRepository clientRepository;
    private final CarRepository carRepository;
    private final RentalBranchRepository rentalBranchRepository;
    private final AdditionalFeeRepository additionalFeeRepository;

    public RentalService(
            RentalRepository rentalRepository,
            ClientRepository clientRepository,
            CarRepository carRepository,
            RentalBranchRepository rentalBranchRepository,
            AdditionalFeeRepository additionalFeeRepository
    ) {
        this.rentalRepository = rentalRepository;
        this.clientRepository = clientRepository;
        this.carRepository = carRepository;
        this.rentalBranchRepository = rentalBranchRepository;
        this.additionalFeeRepository = additionalFeeRepository;
    }

    @Transactional
    @Override
    public RentalDto makeRentalReservation(RentalPayload rentalPayload) {
        validateRentalDates(rentalPayload.getDateFrom(),rentalPayload.getDateTo());
        Client client = validateIfClientExist(rentalPayload.getClientId());
        Car car = validateCar(rentalPayload.getCarId(), rentalPayload.getDateFrom(), rentalPayload.getDateTo());
        RentalBranch pickupBranch = validateRentalBranchPickup(rentalPayload.getPickupBranchId(), car.getRegistrationNumber());
        RentalBranch returnBranch = validateRentalBranchReturn(rentalPayload.getReturnBranchId(), pickupBranch.getRentalCompany().getId());

        Rental rental = client.makeReservation(
                rentalPayload.getDateFrom(),
                rentalPayload.getDateTo(),
                car,
                pickupBranch,
                returnBranch
        );

        return RentalService.rentalToRentalDto(rentalRepository.save(rental));
    }

    @Override
    public TotalPriceWithAdditionalFeesDto getTotalPrice(Long rentalId) {
        Rental rental = rentalRepository
                .findById(rentalId)
                .orElseThrow(() -> new ResourceNotFoundException("Rental not found: " + rentalId));

        return TotalPriceWithAdditionalFeesDto.builder()
                .totalPrice(rental.calculateTotalPrice())
                .additionalFees(
                        rental.getAdditionalFees().stream()
                                .map(RentalService::additionaFeeToAdditionalFeeDto)
                                .toList()
                )
                .build();
    }

    @Transactional
    @Override
    public AdditionalFeeDto addAdditionalFeeToRental(Long rentalId, AdditionalFeePayload additionalFeePayload) {
        Rental rental = rentalRepository
                .findById(rentalId)
                .orElseThrow(() -> new ResourceNotFoundException("Rental not found: " + rentalId));

        AdditionalFee newAdditionalFee = AdditionalFee.builder()
                .feeType(additionalFeePayload.getFeeType())
                .amount(additionalFeePayload.getAmount())
                .description(additionalFeePayload.getDescription())
                .build();

        rental.addNewAdditionalFee(newAdditionalFee);

        return RentalService.additionaFeeToAdditionalFeeDto(additionalFeeRepository.save(newAdditionalFee));
    }

    @Transactional
    @Override
    public void deleteAdditionalFee(Long rentalId, Long feeId) {
        Rental rental = rentalRepository
                .findById(rentalId)
                .orElseThrow(() -> new ResourceNotFoundException("Rental not found: " + rentalId));

        AdditionalFee additionalFee = additionalFeeRepository
                .findById(feeId)
                .orElseThrow(() -> new ResourceNotFoundException("Additional fee not found: " + feeId));

        rental.removeAdditionalFee(additionalFee);
    }

    private void validateRentalDates(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("Date \"from\" must be before date \"to\"");
        }

        if (ChronoUnit.DAYS.between(from, to) < Rental.MIN_DAYS_OF_RENTAL) {
            throw new IllegalArgumentException("Minimum rental duration is " + Rental.MIN_DAYS_OF_RENTAL + " days.");
        }
    }

    private Client validateIfClientExist(Long clientId) {
        return clientRepository
                .findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found: " + clientId));

    }

    private Car validateCar(Long carId, LocalDate from, LocalDate to) {
        Car car = carRepository
                .findById(carId)
                .orElseThrow(() -> new ResourceNotFoundException("Car not found: " + carId));

        if (!car.isAvailable()) {
            throw new IllegalArgumentException("Car is not available.");
        }

        if (!car.isCarAvailableInPeriod(from, to)) {
            throw new IllegalArgumentException("Car is rented in this period.");
        }

        return car;
    }

    private RentalBranch validateRentalBranchPickup(Long pickupId, String registrationNumber) {
        RentalBranch pickupBranch = rentalBranchRepository
                .findById(pickupId)
                .orElseThrow(() -> new ResourceNotFoundException("Rental branch for pickup not found: " + pickupId));

        if (pickupBranch.getCars().stream()
                .noneMatch(car -> car.getRegistrationNumber().equalsIgnoreCase(registrationNumber))) {
            throw new IllegalArgumentException("Chosen car not exist in chosen pickup rental branch");
        }

        return pickupBranch;
    }

    private RentalBranch validateRentalBranchReturn(Long returnId, Long rentalCompanyId) {
        RentalBranch returnBranch = rentalBranchRepository
                .findById(returnId)
                .orElseThrow(() -> new ResourceNotFoundException("Rental branch for return not found: " + returnId));

        if (!Objects.equals(returnBranch.getRentalCompany().getId(), rentalCompanyId)) {
            throw new IllegalArgumentException("Return branch must belong to the same company as pickup branch.");
        }

        return returnBranch;
    }

    public static RentalDto rentalToRentalDto(Rental rental) {
        return RentalDto.builder()
                .id(rental.getId())
                .dateFrom(rental.getDateFrom())
                .dateTo(rental.getDateTo())
                .status(rental.getStatus())
                .client(ClientService.clientToClientDto(rental.getClient()))
                .car(CarService.carToCarDto(rental.getCar()))
                .pickupBranch(RentalBranchService.rentalBranchToRentalBranchDto(rental.getPickupBranch()))
                .returnBranch(RentalBranchService.rentalBranchToRentalBranchDto(rental.getReturnBranch()))
                .totalPrice(rental.calculateTotalPrice())
                .build();
    }

    private static AdditionalFeeDto additionaFeeToAdditionalFeeDto(AdditionalFee additionalFee) {
        return AdditionalFeeDto.builder()
                .id(additionalFee.getId())
                .feeType(additionalFee.getFeeType())
                .description(additionalFee.getDescription())
                .amount(additionalFee.getAmount())
                .build();
    }
}
