package com.car_rental_app.users.workers.employees.payloads;

import com.car_rental_app.rentals.entities.RentalStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class PickupRentalPayload {
    @NotNull(message = "Rental id cannot be null")
    @Min(value = 1, message = "Rental id cannot be lower than 1.")
    private Long rentalId;

    @NotBlank
    @Pattern(regexp = "^[A-Z]{3}-\\d{3}$")
    private String branchCode;

    @NotNull
    private RentalStatus status;
}
