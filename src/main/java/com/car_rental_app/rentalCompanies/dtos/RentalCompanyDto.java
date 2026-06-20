package com.car_rental_app.rentalCompanies.dtos;

import com.car_rental_app.rentalBranches.dtos.RentalBranchDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Builder
@AllArgsConstructor
@Data
public class RentalCompanyDto {
    private Long id;
    private String name;
    private String city;
    private String street;
    private String zipCode;
    private String buildingNumber;
    private String flatNumber;
    private String email;
    private List<String> phoneNumbers;
    private List<RentalBranchDto> rentalBranches;
}
