package com.car_rental_app.rentalBranches.service;

import com.car_rental_app.adresses.Address;
import com.car_rental_app.cars.dtos.CarDto;
import com.car_rental_app.cars.entities.*;
import com.car_rental_app.cars.payloads.CarPayload;
import com.car_rental_app.cars.service.CarService;
import com.car_rental_app.exceptions.ResourceNotFoundException;
import com.car_rental_app.rentalBranches.dtos.RentalBranchDto;
import com.car_rental_app.rentalBranches.entities.RentalBranch;
import com.car_rental_app.rentalBranches.payloads.RentalBranchPostPayload;
import com.car_rental_app.rentalBranches.repositories.RentalBranchRepository;
import com.car_rental_app.users.workers.entities.Worker;
import com.car_rental_app.users.workers.payloads.WorkerPayload;
import com.car_rental_app.users.workers.services.WorkerService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class RentalBranchService
    implements IRentalBranchService {

    private final RentalBranchRepository rentalBranchRepository;

    public RentalBranchService(RentalBranchRepository rentalBranchRepository) {
        this.rentalBranchRepository = rentalBranchRepository;
    }

    @Override
    public List<CarDto> getAvailableCars(Long branchId) {
        RentalBranch rentalBranch = rentalBranchRepository
                .findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException("Rental branch not found: " + branchId));

        return rentalBranch.getCars().stream().map(CarService::carToCarDto).toList();
    }

    @Transactional
    @Override
    public void addCar(Long branchId, CarPayload carPayload) {
        RentalBranch rentalBranch = rentalBranchRepository
                .findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException("Rental branch not found: " + branchId));

        if (rentalBranch.getCars().stream()
                .anyMatch(car -> car.getRegistrationNumber().equalsIgnoreCase(carPayload.getRegistrationNumber()))
        ) {
            throw new IllegalArgumentException(
                    "Car with this registration number: " + carPayload.getRegistrationNumber() + " already exists");
        }

        Car newCar = CarService.carFactoryBaseOnCarType(carPayload);

        rentalBranch.addCar(newCar);
    }

    @Transactional
    @Override
    public void removeCar(Long branchId, String registrationNumber) {
        RentalBranch rentalBranch = rentalBranchRepository
                .findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException("Rental branch not found: " + branchId));

        Car carToDelete = rentalBranch.getCars().stream()
                .filter(car -> car.getRegistrationNumber().equalsIgnoreCase(registrationNumber))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Car with this registration number: " + registrationNumber + " don't exists.")
                );

        rentalBranch.removeCar(carToDelete);
    }

    @Transactional
    @Override
    public void addWorker(Long branchId, WorkerPayload workerPayload) {
        RentalBranch rentalBranch = rentalBranchRepository
                .findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException("Rental branch not found: " + branchId));

        if (rentalBranch.getWorkers().stream()
                .anyMatch(worker -> worker.getPesel().equalsIgnoreCase(workerPayload.getPesel()))) {
            throw new IllegalArgumentException("Worker with pesel: " + workerPayload.getPesel() + " already exists");
        }

        Worker newWorker = WorkerService.workerPayloadToWorker(workerPayload);

        rentalBranch.addWorker(newWorker);
    }

    @Transactional
    @Override
    public void removeWorker(Long branchId, Long workerId) {
        RentalBranch rentalBranch = rentalBranchRepository
                .findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException("Rental branch not found: " + branchId));

        Worker workerToDelete = rentalBranch.getWorkers().stream()
                .filter(worker -> Objects.equals(worker.getId(), workerId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Worker not found " + workerId));

        rentalBranch.removeWorker(workerToDelete);
    }

    public static RentalBranch rentalBranchPayloadToRentalBranch(RentalBranchPostPayload rentalBranchPostPayload) {
        return RentalBranch.builder()
                .branchCode(rentalBranchPostPayload.getBranchCode())
                .openFrom(rentalBranchPostPayload.getOpenFrom())
                .openTo(rentalBranchPostPayload.getOpenTo())
                .address(Address.builder()
                        .city(rentalBranchPostPayload.getCity())
                        .street(rentalBranchPostPayload.getStreet())
                        .zipCode(rentalBranchPostPayload.getZipCode())
                        .buildingNumber(rentalBranchPostPayload.getBuildingNumber())
                        .flatNumber(rentalBranchPostPayload.getFlatNumber())
                        .build())
                .build();
    }

    public static RentalBranchDto rentalBranchToRentalBranchDto(RentalBranch rentalBranch) {
        return RentalBranchDto.builder()
                .id(rentalBranch.getId())
                .branchCode(rentalBranch.getBranchCode())
                .openFrom(rentalBranch.getOpenFrom())
                .openTo(rentalBranch.getOpenTo())
                .city(rentalBranch.getAddress().getCity())
                .street(rentalBranch.getAddress().getStreet())
                .zipCode(rentalBranch.getAddress().getZipCode())
                .buildingNumber(rentalBranch.getAddress().getBuildingNumber())
                .flatNumber(rentalBranch.getAddress().getFlatNumber())
                .rentalCompanyName(rentalBranch.getRentalCompany().getName())
                .build();
    }
}
