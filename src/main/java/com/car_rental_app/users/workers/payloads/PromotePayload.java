package com.car_rental_app.users.workers.payloads;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.pl.PESEL;

@Data
public class PromotePayload {
    @NotNull
    @Min(1)
    private Long employeeId;

    @PESEL
    private String pesel;

    @NotNull
    @Min(1)
    private Long rentalBranchId;
}
