package com.car_rental_app.rentalCompanies.controller;

import com.car_rental_app.rentalBranches.payloads.RentalBranchPostPayload;
import com.car_rental_app.rentalCompanies.dtos.RentalCompanyDto;
import com.car_rental_app.rentalCompanies.service.IRentalCompanyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/companies")
public class RentalCompanyController {

    private final IRentalCompanyService rentalCompanyService;

    public RentalCompanyController(IRentalCompanyService rentalCompanyService) {
        this.rentalCompanyService = rentalCompanyService;
    }

    @GetMapping
    public ResponseEntity<List<RentalCompanyDto>> getAllRentalCompanies() {
        return ResponseEntity.ok().body(rentalCompanyService.getAllRentalCompanies());
    }

    @PostMapping("/{companyId}/branches")
    public ResponseEntity<Void> addBranch(
            @PathVariable Long companyId,
            @Valid @RequestBody RentalBranchPostPayload rentalBranchPostPayload
    ) {
        rentalCompanyService.addRentalBranch(companyId, rentalBranchPostPayload);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/{companyId}/branches/{branchId}")
    public ResponseEntity<Void> removeBranch(
            @PathVariable Long companyId,
            @PathVariable Long branchId
    ) {
        rentalCompanyService.removeRentalBranch(companyId, branchId);
        return ResponseEntity.noContent().build();
    }
}
