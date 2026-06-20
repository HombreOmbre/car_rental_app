package com.car_rental_app.rentals.payloads;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RentalPayload {
    @NotNull
    @Future
    private LocalDate dateFrom;

    @NotNull
    @Future
    private LocalDate dateTo;

    @NotNull
    @Min(1)
    private Long clientId;

    @NotNull
    @Min(1)
    private Long carId;

    @NotNull
    @Min(1)
    private Long pickupBranchId;

    @NotNull
    @Min(1)
    private Long returnBranchId;
}
