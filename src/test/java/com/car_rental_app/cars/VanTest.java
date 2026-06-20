package com.car_rental_app.cars;

import com.car_rental_app.cars.entities.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;

class VanTest {

    @Test
    void calculateRentalPriceAddsWeightFeeToBase() {
        assertThat(van(500.0).calculateRentalPrice(5))
                .isEqualByComparingTo("550.0");
    }

    @Test
    void calculateRentalPriceWithSmallWeight() {
        assertThat(van(10.0).calculateRentalPrice(5))
                .isEqualByComparingTo("501.0");
    }

    private Van van(double maxLoadWeight) {
        return Van.builder()
                .brand("Ford").model("Transit")
                .registrationNumber("WA1234A")
                .dateOfPurchase(LocalDate.of(2022, 1, 1))
                .status(CarStatus.AVAILABLE)
                .isElectric(false)
                .gearbox(GearboxType.MANUAL)
                .price(new BigDecimal("100.00"))
                .maxLoadWeight(maxLoadWeight)
                .build();
    }
}
