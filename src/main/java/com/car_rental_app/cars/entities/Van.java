package com.car_rental_app.cars.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@Entity
@SuperBuilder
@Table(name = "van")
public class Van
    extends Car {

    protected Van() {}

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    @Column(name = "maxLoadWeight", nullable = false)
    private Double maxLoadWeight;

    @Override
    public BigDecimal calculateRentalPrice(int days) {
        BigDecimal base = this.price.multiply(BigDecimal.valueOf(days));
        BigDecimal multiplyByWeight = BigDecimal.valueOf(maxLoadWeight).multiply(new BigDecimal("0.1"));

        return base.add(multiplyByWeight);
    }
}
