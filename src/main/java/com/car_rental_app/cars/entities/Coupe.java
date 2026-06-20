package com.car_rental_app.cars.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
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
@Table(name = "coupe")
public class Coupe
    extends Car {

    protected Coupe() {}

    @NotNull
    @Column(name = "isConvertible", nullable = false)
    private Boolean isConvertible;

    @Override
    public BigDecimal calculateRentalPrice(int days) {
        BigDecimal base = this.price.multiply(BigDecimal.valueOf(days));

        if (isConvertible) {
            base = base.multiply(new BigDecimal("1.15"));
        }

        return base;
    }
}
