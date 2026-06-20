package com.car_rental_app.rentals.additionalFees.dtos;

import com.car_rental_app.rentals.additionalFees.entities.FeeType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class AdditionalFeeDto {
    private Long id;
    private FeeType feeType;
    private BigDecimal amount;
    private String description;
}
