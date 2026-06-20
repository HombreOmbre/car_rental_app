package com.car_rental_app.users.workers.entities;

import com.car_rental_app.rentalBranches.entities.RentalBranch;
import com.car_rental_app.users.entities.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@SuperBuilder
@Entity
@Table(name = "worker")
public abstract class Worker
    extends User {

    protected Worker() {}

    @NotNull
    @Column(name = "hireDate", nullable = false)
    protected LocalDate hireDate;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "employmentType", nullable = false)
    protected EmploymentType employmentType;

    @NotNull
    @Column(name = "salary", nullable = false)
    protected BigDecimal salary;

    @ManyToOne
    @JoinColumn(name = "rentalBranch")
    protected RentalBranch rentalBranch;

    public abstract BigDecimal calculateSalary();
}
