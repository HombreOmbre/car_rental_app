package com.car_rental_app.rentals;

import com.car_rental_app.cars.entities.*;
import com.car_rental_app.cars.repository.CarRepository;
import com.car_rental_app.exceptions.ResourceNotFoundException;
import com.car_rental_app.rentalBranches.entities.RentalBranch;
import com.car_rental_app.rentalBranches.repositories.RentalBranchRepository;
import com.car_rental_app.rentalCompanies.entities.RentalCompany;
import com.car_rental_app.rentals.additionalFees.dtos.AdditionalFeeDto;
import com.car_rental_app.rentals.additionalFees.entities.AdditionalFee;
import com.car_rental_app.rentals.additionalFees.entities.FeeType;
import com.car_rental_app.rentals.additionalFees.payloads.AdditionalFeePayload;
import com.car_rental_app.rentals.additionalFees.repositories.AdditionalFeeRepository;
import com.car_rental_app.rentals.dtos.TotalPriceWithAdditionalFeesDto;
import com.car_rental_app.rentals.entities.Rental;
import com.car_rental_app.rentals.entities.RentalStatus;
import com.car_rental_app.rentals.payloads.RentalPayload;
import com.car_rental_app.rentals.repository.RentalRepository;
import com.car_rental_app.rentals.services.RentalService;
import com.car_rental_app.users.clients.entities.Client;
import com.car_rental_app.users.clients.repository.ClientRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RentalServiceTest {

    @Mock private RentalRepository rentalRepository;
    @Mock private ClientRepository clientRepository;
    @Mock private CarRepository carRepository;
    @Mock private RentalBranchRepository rentalBranchRepository;
    @Mock private AdditionalFeeRepository additionalFeeRepository;

    @InjectMocks
    private RentalService rentalService;

    private static final LocalDate FROM = LocalDate.of(2026, 8, 1);
    private static final LocalDate TO   = LocalDate.of(2026, 8, 10);

    @Test
    void makeRentalReservationWhenDateFromAfterDateToThrowsIllegalArgument() {
        assertThatThrownBy(() -> rentalService.makeRentalReservation(
                payload(LocalDate.of(2026, 8, 10), LocalDate.of(2026, 8, 1))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("before");
    }

    @Test
    void makeRentalReservationWhenDurationLessThan3DaysThrowsIllegalArgument() {
        assertThatThrownBy(() -> rentalService.makeRentalReservation(
                payload(FROM, FROM.plusDays(2))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("3 days");
    }

    @Test
    void makeRentalReservationWhenClientNotFoundThrowsResourceNotFoundException() {
        when(clientRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> rentalService.makeRentalReservation(payload(FROM, TO)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void makeRentalReservationWhenCarNotFoundThrowsResourceNotFoundException() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(mock(Client.class)));
        when(carRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> rentalService.makeRentalReservation(payload(FROM, TO)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void makeRentalReservationWhenCarNotAvailableThrowsIllegalArgument() {
        Car car = mock(Car.class);
        when(clientRepository.findById(1L)).thenReturn(Optional.of(mock(Client.class)));
        when(carRepository.findById(1L)).thenReturn(Optional.of(car));
        when(car.isAvailable()).thenReturn(false);

        assertThatThrownBy(() -> rentalService.makeRentalReservation(payload(FROM, TO)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("not available");
    }

    @Test
    void makeRentalReservationWhenCarNotAvailableInPeriodThrowsIllegalArgument() {
        Car car = mock(Car.class);
        when(clientRepository.findById(1L)).thenReturn(Optional.of(mock(Client.class)));
        when(carRepository.findById(1L)).thenReturn(Optional.of(car));
        when(car.isAvailable()).thenReturn(true);
        when(car.isCarAvailableInPeriod(FROM, TO)).thenReturn(false);

        assertThatThrownBy(() -> rentalService.makeRentalReservation(payload(FROM, TO)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("rented in this period");
    }

    @Test
    void makeRentalReservationWhenPickupBranchNotFoundThrowsResourceNotFoundException() {
        Car car = availableMockCar();
        when(clientRepository.findById(1L)).thenReturn(Optional.of(mock(Client.class)));
        when(carRepository.findById(1L)).thenReturn(Optional.of(car));
        when(rentalBranchRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> rentalService.makeRentalReservation(payload(FROM, TO)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void makeRentalReservationWhenCarNotInPickupBranchThrowsIllegalArgument() {
        Car car = availableMockCar();
        RentalBranch pickupBranch = RentalBranch.builder()
                .branchCode("WAR-001")
                .cars(new ArrayList<>())
                .workers(new ArrayList<>()).rentalPickups(new ArrayList<>()).rentalReturns(new ArrayList<>())
                .build();
        when(clientRepository.findById(1L)).thenReturn(Optional.of(mock(Client.class)));
        when(carRepository.findById(1L)).thenReturn(Optional.of(car));
        when(rentalBranchRepository.findById(1L)).thenReturn(Optional.of(pickupBranch));

        assertThatThrownBy(() -> rentalService.makeRentalReservation(payload(FROM, TO)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("not exist in chosen pickup");
    }

    @Test
    void makeRentalReservationWhenReturnBranchNotFoundThrowsResourceNotFoundException() {
        Car car = availableMockCar();
        RentalCompany company = RentalCompany.builder().id(1L)
                .rentalBranches(new ArrayList<>()).phoneNumbers(new ArrayList<>()).build();
        when(clientRepository.findById(1L)).thenReturn(Optional.of(mock(Client.class)));
        when(carRepository.findById(1L)).thenReturn(Optional.of(car));
        when(rentalBranchRepository.findById(1L)).thenReturn(Optional.of(branchWithCar(car, company)));
        when(rentalBranchRepository.findById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> rentalService.makeRentalReservation(payload(FROM, TO)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void makeRentalReservationWhenReturnBranchDifferentCompanyThrowsIllegalArgument() {
        Car car = availableMockCar();
        RentalCompany company1 = RentalCompany.builder().id(1L)
                .rentalBranches(new ArrayList<>()).phoneNumbers(new ArrayList<>()).build();
        RentalCompany company2 = RentalCompany.builder().id(2L)
                .rentalBranches(new ArrayList<>()).phoneNumbers(new ArrayList<>()).build();
        RentalBranch returnBranch = RentalBranch.builder()
                .branchCode("GDA-001").rentalCompany(company2)
                .cars(new ArrayList<>()).workers(new ArrayList<>())
                .rentalPickups(new ArrayList<>()).rentalReturns(new ArrayList<>())
                .build();
        when(clientRepository.findById(1L)).thenReturn(Optional.of(mock(Client.class)));
        when(carRepository.findById(1L)).thenReturn(Optional.of(car));
        when(rentalBranchRepository.findById(1L)).thenReturn(Optional.of(branchWithCar(car, company1)));
        when(rentalBranchRepository.findById(2L)).thenReturn(Optional.of(returnBranch));

        assertThatThrownBy(() -> rentalService.makeRentalReservation(payload(FROM, TO)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("same company");
    }

    @Test
    void getTotalPriceWhenRentalNotFoundThrowsResourceNotFoundException() {
        when(rentalRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> rentalService.getTotalPrice(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getTotalPriceSuccess() {
        when(rentalRepository.findById(1L)).thenReturn(Optional.of(rentalWithCar()));

        TotalPriceWithAdditionalFeesDto result = rentalService.getTotalPrice(1L);

        assertThat(result.getTotalPrice()).isEqualByComparingTo("500.00");
        assertThat(result.getAdditionalFees()).isEmpty();
    }

    @Test
    void addAdditionalFeeToRentalWhenRentalNotFoundThrowsResourceNotFoundException() {
        when(rentalRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> rentalService.addAdditionalFeeToRental(1L, feePayload()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void addAdditionalFeeToRentalSuccess() {
        AdditionalFee savedFee = AdditionalFee.builder()
                .id(1L).feeType(FeeType.DAMAGE)
                .amount(new BigDecimal("50.00"))
                .description("Small scratch on door").build();
        when(rentalRepository.findById(1L)).thenReturn(Optional.of(rentalWithCar()));
        when(additionalFeeRepository.save(any())).thenReturn(savedFee);

        AdditionalFeeDto result = rentalService.addAdditionalFeeToRental(1L, feePayload());

        assertThat(result.getFeeType()).isEqualTo(FeeType.DAMAGE);
        assertThat(result.getAmount()).isEqualByComparingTo("50.00");
    }

    @Test
    void deleteAdditionalFeeWhenRentalNotFoundThrowsResourceNotFoundException() {
        when(rentalRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> rentalService.deleteAdditionalFee(1L, 5L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteAdditionalFeeWhenFeeNotFoundThrowsResourceNotFoundException() {
        when(rentalRepository.findById(1L)).thenReturn(Optional.of(rentalWithCar()));
        when(additionalFeeRepository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> rentalService.deleteAdditionalFee(1L, 5L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteAdditionalFeeWhenFeeNotInRentalThrowsIllegalArgument() {
        AdditionalFee fee = AdditionalFee.builder()
                .id(5L).feeType(FeeType.DAMAGE)
                .amount(new BigDecimal("50.00"))
                .description("Small scratch on door").build();
        when(rentalRepository.findById(1L)).thenReturn(Optional.of(rentalWithCar()));
        when(additionalFeeRepository.findById(5L)).thenReturn(Optional.of(fee));

        assertThatThrownBy(() -> rentalService.deleteAdditionalFee(1L, 5L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("no such additional fee");
    }

    @Test
    void deleteAdditionalFeeSuccessFeeRemoved() {
        AdditionalFee fee = AdditionalFee.builder()
                .id(5L).feeType(FeeType.DAMAGE)
                .amount(new BigDecimal("50.00"))
                .description("Small scratch on door").build();
        Rental rental = rentalWithCar();
        rental.addNewAdditionalFee(fee);
        when(rentalRepository.findById(1L)).thenReturn(Optional.of(rental));
        when(additionalFeeRepository.findById(5L)).thenReturn(Optional.of(fee));

        rentalService.deleteAdditionalFee(1L, 5L);

        assertThat(rental.getAdditionalFees()).isEmpty();
    }

    private RentalPayload payload(LocalDate from, LocalDate to) {
        return new RentalPayload(from, to, 1L, 1L, 1L, 2L);
    }

    private Car availableMockCar() {
        Car car = mock(Car.class);
        when(car.isAvailable()).thenReturn(true);
        when(car.isCarAvailableInPeriod(FROM, TO)).thenReturn(true);
        when(car.getRegistrationNumber()).thenReturn("WA1234A");
        return car;
    }

    private RentalBranch branchWithCar(Car car, RentalCompany company) {
        return RentalBranch.builder()
                .branchCode("WAR-001").rentalCompany(company)
                .cars(new ArrayList<>(List.of(car)))
                .workers(new ArrayList<>()).rentalPickups(new ArrayList<>()).rentalReturns(new ArrayList<>())
                .build();
    }

    private Rental rentalWithCar() {
        Coupe car = Coupe.builder()
                .brand("BMW").model("4 Series").registrationNumber("WA1234A")
                .dateOfPurchase(LocalDate.of(2022, 1, 1))
                .status(CarStatus.AVAILABLE).isElectric(false)
                .gearbox(GearboxType.AUTOMATIC)
                .price(new BigDecimal("100.00")).isConvertible(false).build();
        return Rental.builder()
                .dateFrom(LocalDate.of(2026, 8, 1))
                .dateTo(LocalDate.of(2026, 8, 6))
                .status(RentalStatus.RESERVED)
                .car(car)
                .additionalFees(new ArrayList<>())
                .build();
    }

    private AdditionalFeePayload feePayload() {
        AdditionalFeePayload p = new AdditionalFeePayload();
        p.setFeeType(FeeType.DAMAGE);
        p.setAmount(new BigDecimal("50.00"));
        p.setDescription("Small scratch on door");
        return p;
    }
}
