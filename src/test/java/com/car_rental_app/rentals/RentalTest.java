package com.car_rental_app.rentals;

import com.car_rental_app.cars.entities.*;
import com.car_rental_app.rentals.additionalFees.entities.AdditionalFee;
import com.car_rental_app.rentals.additionalFees.entities.FeeType;
import com.car_rental_app.rentals.entities.Rental;
import com.car_rental_app.rentals.entities.RentalStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;

import static org.assertj.core.api.Assertions.*;

class RentalTest {

    private Rental rental;

    @BeforeEach
    void setUp() {
        Coupe car = Coupe.builder()
                .brand("BMW").model("4 Series").registrationNumber("WA1234A")
                .dateOfPurchase(LocalDate.of(2022, 1, 1))
                .status(CarStatus.AVAILABLE).isElectric(false)
                .gearbox(GearboxType.AUTOMATIC)
                .price(new BigDecimal("100.00")).isConvertible(false).build();

        rental = Rental.builder()
                .dateFrom(LocalDate.of(2026, 8, 1))
                .dateTo(LocalDate.of(2026, 8, 6))
                .status(RentalStatus.RESERVED)
                .car(car)
                .additionalFees(new ArrayList<>())
                .build();
    }

    @Test
    void getRentalDurationCalculatesDays() {
        assertThat(rental.getRentalDuration()).isEqualTo(5);
    }

    @Test
    void calculateTotalPriceOfAdditionalFeesEmptyList() {
        assertThat(rental.calculateTotalPriceOfAdditionalFees())
                .isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void calculateTotalPriceOfAdditionalFeesSumsAmounts() {
        rental.addNewAdditionalFee(fee("30.00"));
        rental.addNewAdditionalFee(fee("20.00"));

        assertThat(rental.calculateTotalPriceOfAdditionalFees())
                .isEqualByComparingTo("50.00");
    }

    @Test
    void calculateTotalPriceAddsCarPriceAndFees() {
        rental.addNewAdditionalFee(fee("50.00"));

        assertThat(rental.calculateTotalPrice()).isEqualByComparingTo("550.00");
    }

    @Test
    void addNewAdditionalFeeFeeAddedToList() {
        AdditionalFee f = fee("30.00");

        rental.addNewAdditionalFee(f);

        assertThat(rental.getAdditionalFees()).containsExactly(f);
    }

    @Test
    void addNewAdditionalFeeSetsRentalOnFee() {
        AdditionalFee f = fee("30.00");

        rental.addNewAdditionalFee(f);

        assertThat(f.getRental()).isEqualTo(rental);
    }

    @Test
    void removeAdditionalFeeFeeRemovedFromList() {
        AdditionalFee f = fee("30.00");
        rental.addNewAdditionalFee(f);

        rental.removeAdditionalFee(f);

        assertThat(rental.getAdditionalFees()).isEmpty();
    }

    @Test
    void removeAdditionalFeeClearsRentalOnFee() {
        AdditionalFee f = fee("30.00");
        rental.addNewAdditionalFee(f);

        rental.removeAdditionalFee(f);

        assertThat(f.getRental()).isNull();
    }

    @Test
    void removeAdditionalFeeWhenFeeNotInListThrowsIllegalArgument() {
        AdditionalFee f = fee("30.00");

        assertThatThrownBy(() -> rental.removeAdditionalFee(f))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("no such additional fee");
    }

    @Test
    void changeRentalStatusUpdatesStatus() {
        rental.changeRentalStatus(RentalStatus.ACTIVE);

        assertThat(rental.getStatus()).isEqualTo(RentalStatus.ACTIVE);
    }

    private AdditionalFee fee(String amount) {
        return AdditionalFee.builder()
                .feeType(FeeType.DAMAGE)
                .amount(new BigDecimal(amount))
                .description("Test fee description")
                .build();
    }
}
