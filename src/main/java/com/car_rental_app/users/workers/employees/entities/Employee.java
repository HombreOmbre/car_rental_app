package com.car_rental_app.users.workers.employees.entities;

import com.car_rental_app.cars.entities.CarStatus;
import com.car_rental_app.rentals.additionalFees.entities.AdditionalFee;
import com.car_rental_app.rentals.entities.Rental;
import com.car_rental_app.rentals.entities.RentalStatus;
import com.car_rental_app.users.workers.entities.Worker;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@SuperBuilder
@Entity
@Table(name = "employee")
public class Employee
    extends Worker {
    protected Employee() {}

    @NotNull
    @Min(1)
    @Max(5)
    @Column(name = "performanceRating", nullable = false)
    private Integer performanceRating;

    @Override
    public BigDecimal calculateSalary() {
        BigDecimal multiplier = BigDecimal.valueOf(((double) performanceRating / 10) + 1.0);
        return salary.multiply(multiplier);
    }

    public void processPickup(Rental rental, RentalStatus rentalStatus) {
        rental.changeRentalStatus(rentalStatus);
    }

    public void processReturn(Rental rental, RentalStatus rentalStatus, CarStatus carStatus, List<AdditionalFee> fees) {
        rental.changeRentalStatus(rentalStatus);
        rental.getCar().changeCarStatus(carStatus);
        fees.forEach(rental::addNewAdditionalFee);
    }
}
