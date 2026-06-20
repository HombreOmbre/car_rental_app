package com.car_rental_app.rentalCompanies.service;

import com.car_rental_app.rentalBranches.payloads.RentalBranchPostPayload;
import com.car_rental_app.rentalCompanies.dtos.RentalCompanyDto;

import java.util.List;

public interface IRentalCompanyService {
    List<RentalCompanyDto> getAllRentalCompanies();
    void addRentalBranch(Long companyId, RentalBranchPostPayload rentalBranchPayload);
    void removeRentalBranch(Long companyId, Long branchId);
}
