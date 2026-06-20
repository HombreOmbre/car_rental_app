package com.car_rental_app.users.workers.payloads;

import jakarta.persistence.Column;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.pl.PESEL;

@Data
public class DemotePayload {
    @NotNull
    @Min(1)
    private Long managerId;

    @PESEL
    private String pesel;

    @NotNull
    @Min(1)
    private Long rentalBranchId;

    @NotNull
    @Min(1)
    @Max(5)
    @Column(name = "performanceRating", nullable = false)
    private Integer performanceRating;
}
