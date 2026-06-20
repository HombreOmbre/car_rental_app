package com.car_rental_app.rentals.dtos;

import com.car_rental_app.rentals.additionalFees.dtos.AdditionalFeeDto;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class TotalPriceWithAdditionalFeesDto {
    private BigDecimal totalPrice;
    private List<AdditionalFeeDto> additionalFees;
}
