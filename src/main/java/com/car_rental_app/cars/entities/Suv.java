package com.car_rental_app.cars.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@AllArgsConstructor
@SuperBuilder
@Table(name = "suv")
public class Suv
    extends Car {

    protected Suv() {}

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "offRoadLevel", nullable = false)
    private OffRoadLevel offRoadLevel;

    @Override
    public BigDecimal calculateRentalPrice(int days) {
        BigDecimal multiplier = switch (offRoadLevel) {
            case LOW -> new BigDecimal("1.00");
            case MEDIUM -> new BigDecimal("1.10");
            case HIGH -> new BigDecimal("1.25");
        };

        return price.multiply(BigDecimal.valueOf(days)).multiply(multiplier);
    }
}
