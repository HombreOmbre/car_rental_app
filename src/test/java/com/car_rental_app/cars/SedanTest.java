package com.car_rental_app.cars;

import com.car_rental_app.cars.entities.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;

class SedanTest {

    @Test
    void calculateRentalPriceLevel1() {
        assertThat(sedan(1).calculateRentalPrice(5))
                .isEqualByComparingTo("550.00");
    }

    @Test
    void calculateRentalPriceLevel3() {
        assertThat(sedan(3).calculateRentalPrice(5))
                .isEqualByComparingTo("650.00");
    }

    @Test
    void calculateRentalPriceLevel5() {
        assertThat(sedan(5).calculateRentalPrice(5))
                .isEqualByComparingTo("750.00");
    }

    private Sedan sedan(int executiveLevel) {
        return Sedan.builder()
                .brand("Mercedes").model("E-Class")
                .registrationNumber("WA1234A")
                .dateOfPurchase(LocalDate.of(2022, 1, 1))
                .status(CarStatus.AVAILABLE)
                .isElectric(false)
                .gearbox(GearboxType.AUTOMATIC)
                .price(new BigDecimal("100.00"))
                .executiveLevel(executiveLevel)
                .build();
    }
}
