package com.car_rental_app.users.workers.managers.entities;

import com.car_rental_app.users.workers.entities.Worker;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Getter
@Setter
@SuperBuilder
@Entity
@Table(name = "manager")
public class Manager
    extends Worker {

    protected Manager() {}

    private static final BigDecimal BONUS_PERCENTAGE = new BigDecimal("0.15");

    @Override
    public BigDecimal calculateSalary() {
        return salary.multiply(BONUS_PERCENTAGE.add(BigDecimal.valueOf(1)));
    }
}
