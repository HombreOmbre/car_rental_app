package com.car_rental_app.cars;

import com.car_rental_app.cars.entities.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;

class SuvTest {

    @Test
    void calculateRentalPriceLowOffRoad() {
        assertThat(suv(OffRoadLevel.LOW).calculateRentalPrice(5))
                .isEqualByComparingTo("500.00");
    }

    @Test
    void calculateRentalPriceMediumOffRoad() {
        assertThat(suv(OffRoadLevel.MEDIUM).calculateRentalPrice(5))
                .isEqualByComparingTo("550.00");
    }

    @Test
    void calculateRentalPriceHighOffRoad() {
        assertThat(suv(OffRoadLevel.HIGH).calculateRentalPrice(5))
                .isEqualByComparingTo("625.00");
    }

    private Suv suv(OffRoadLevel level) {
        return Suv.builder()
                .brand("Toyota").model("Land Cruiser")
                .registrationNumber("WA1234A")
                .dateOfPurchase(LocalDate.of(2022, 1, 1))
                .status(CarStatus.AVAILABLE)
                .isElectric(false)
                .gearbox(GearboxType.AUTOMATIC)
                .price(new BigDecimal("100.00"))
                .offRoadLevel(level)
                .build();
    }
}
