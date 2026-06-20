package com.car_rental_app.cars;

import com.car_rental_app.cars.entities.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;

class CoupeTest {

    @Test
    void calculateRentalPriceNonConvertibleNoMultiplier() {
        assertThat(coupe(false).calculateRentalPrice(5))
                .isEqualByComparingTo("500.00");
    }

    @Test
    void calculateRentalPriceConvertibleAppliesMultiplier() {
        assertThat(coupe(true).calculateRentalPrice(5))
                .isEqualByComparingTo("575.00");
    }

    private Coupe coupe(boolean isConvertible) {
        return Coupe.builder()
                .brand("Audi").model("A5")
                .registrationNumber("WA1234A")
                .dateOfPurchase(LocalDate.of(2022, 1, 1))
                .status(CarStatus.AVAILABLE)
                .isElectric(false)
                .gearbox(GearboxType.AUTOMATIC)
                .price(new BigDecimal("100.00"))
                .isConvertible(isConvertible)
                .build();
    }
}
