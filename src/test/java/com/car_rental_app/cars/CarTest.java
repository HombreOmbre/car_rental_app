package com.car_rental_app.cars;

import com.car_rental_app.cars.entities.*;
import com.car_rental_app.rentals.entities.Rental;
import com.car_rental_app.rentals.entities.RentalStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;

class CarTest {

    private Coupe car;

    @BeforeEach
    void setUp() {
        car = Coupe.builder()
                .brand("BMW").model("4 Series")
                .registrationNumber("WA1234A")
                .dateOfPurchase(LocalDate.of(2022, 1, 1))
                .status(CarStatus.AVAILABLE)
                .isElectric(false)
                .gearbox(GearboxType.AUTOMATIC)
                .price(new BigDecimal("200.00"))
                .isConvertible(false)
                .build();
    }

    @Test
    void isAvailableWhenStatusIsAvailableReturnsTrue() {
        assertThat(car.isAvailable()).isTrue();
    }

    @Test
    void isAvailableWhenStatusIsServiceReturnsFalse() {
        car.setStatus(CarStatus.SERVICE);
        assertThat(car.isAvailable()).isFalse();
    }

    @Test
    void addRentalWhenNullThrowsIllegalArgument() {
        assertThatThrownBy(() -> car.addRental(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Rental cannot be null.");
    }

    @Test
    void changeCarStatusWhenNullThrowsIllegalArgument() {
        assertThatThrownBy(() -> car.changeCarStatus(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Car status cannot be null");
    }

    @Test
    void changeCarStatusSetsNewStatus() {
        car.changeCarStatus(CarStatus.SERVICE);
        assertThat(car.getStatus()).isEqualTo(CarStatus.SERVICE);
    }

    @Test
    void isCarAvailableInPeriodWhenNoRentalsReturnsTrue() {
        assertThat(car.isCarAvailableInPeriod(
                LocalDate.of(2026, 7, 1),
                LocalDate.of(2026, 7, 10)
        )).isTrue();
    }

    @Test
    void isCarAvailableInPeriodWhenRentalIsCompletedReturnsTrue() {
        car.getRentals().add(rentalWith(
                LocalDate.of(2026, 7, 1),
                LocalDate.of(2026, 7, 10),
                RentalStatus.COMPLETED
        ));
        assertThat(car.isCarAvailableInPeriod(
                LocalDate.of(2026, 7, 1),
                LocalDate.of(2026, 7, 10)
        )).isTrue();
    }

    @Test
    void isCarAvailableInPeriodWhenRentalIsCancelledReturnsTrue() {
        car.getRentals().add(rentalWith(
                LocalDate.of(2026, 7, 1),
                LocalDate.of(2026, 7, 10),
                RentalStatus.CANCELLED
        ));
        assertThat(car.isCarAvailableInPeriod(
                LocalDate.of(2026, 7, 1),
                LocalDate.of(2026, 7, 10)
        )).isTrue();
    }

    @Test
    void isCarAvailableInPeriodWhenPeriodsTouchingReturnsTrue() {
        car.getRentals().add(rentalWith(
                LocalDate.of(2026, 7, 10),
                LocalDate.of(2026, 7, 20),
                RentalStatus.RESERVED
        ));
        assertThat(car.isCarAvailableInPeriod(
                LocalDate.of(2026, 7, 5),
                LocalDate.of(2026, 7, 10)
        )).isTrue();
    }

    @Test
    void isCarAvailableInPeriodWhenPeriodsOverlapReturnsFalse() {
        car.getRentals().add(rentalWith(
                LocalDate.of(2026, 7, 10),
                LocalDate.of(2026, 7, 20),
                RentalStatus.ACTIVE
        ));
        assertThat(car.isCarAvailableInPeriod(
                LocalDate.of(2026, 7, 15),
                LocalDate.of(2026, 7, 25)
        )).isFalse();
    }

    @Test
    void isCarAvailableInPeriodWhenRequestedPeriodContainsExistingRentalReturnsFalse() {
        car.getRentals().add(rentalWith(
                LocalDate.of(2026, 7, 10),
                LocalDate.of(2026, 7, 15),
                RentalStatus.RESERVED
        ));
        assertThat(car.isCarAvailableInPeriod(
                LocalDate.of(2026, 7, 5),
                LocalDate.of(2026, 7, 20)
        )).isFalse();
    }

    private Rental rentalWith(LocalDate from, LocalDate to, RentalStatus status) {
        return Rental.builder()
                .dateFrom(from)
                .dateTo(to)
                .status(status)
                .build();
    }
}
