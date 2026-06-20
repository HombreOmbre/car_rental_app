package com.car_rental_app.rentals.additionalFees.payloads;

import com.car_rental_app.rentals.additionalFees.entities.FeeType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
public class AdditionalFeePayload {
    @NotNull
    @Enumerated(EnumType.STRING)
    private FeeType feeType;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal amount;

    @NotBlank
    @Size(min = 5, max = 500)
    private String description;
}
