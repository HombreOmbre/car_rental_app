package com.car_rental_app.cars.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Getter
@Setter
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(name = "sedan")
public class Sedan
    extends Car {

    protected Sedan() {}

    @NotNull
    @Min(1)
    @Max(5)
    @Column(name = "executiveLevel", nullable = false)
    private Integer executiveLevel;

    @Override
    public BigDecimal calculateRentalPrice(int days) {
        BigDecimal levelAsPercentage = BigDecimal.valueOf(executiveLevel)
                .divide(BigDecimal.valueOf(10), 2, RoundingMode.HALF_UP)
                .add(new BigDecimal("1"));

        return this.price.multiply(BigDecimal.valueOf(days)).multiply(levelAsPercentage);
    }
}
