package com.car_rental_app.rentalBranches.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RentalBranchDto {
    private Long id;
    private String branchCode;
    private LocalTime openFrom;
    private LocalTime openTo;
    private String city;
    private String street;
    private String zipCode;
    private String buildingNumber;
    private String flatNumber;
    private String rentalCompanyName;
}
