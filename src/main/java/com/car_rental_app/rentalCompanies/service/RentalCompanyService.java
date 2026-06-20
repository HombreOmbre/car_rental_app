package com.car_rental_app.rentalCompanies.service;

import com.car_rental_app.exceptions.ResourceNotFoundException;
import com.car_rental_app.rentalBranches.entities.RentalBranch;
import com.car_rental_app.rentalBranches.payloads.RentalBranchPostPayload;
import com.car_rental_app.rentalBranches.service.RentalBranchService;
import com.car_rental_app.rentalCompanies.dtos.RentalCompanyDto;
import com.car_rental_app.rentalCompanies.entities.RentalCompany;
import com.car_rental_app.rentalCompanies.repository.RentalCompanyRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class RentalCompanyService
    implements IRentalCompanyService{
    private final RentalCompanyRepository rentalCompanyRepository;

    public RentalCompanyService(RentalCompanyRepository rentalCompanyRepository) {
        this.rentalCompanyRepository = rentalCompanyRepository;
    }

    @Override
    public List<RentalCompanyDto> getAllRentalCompanies() {
        return rentalCompanyRepository.findAll().stream().map(this::rentalCompanyToRentalCompanyDto).toList();
    }

    @Transactional
    @Override
    public void addRentalBranch(Long companyId, RentalBranchPostPayload rentalBranchPostPayload) {
        RentalCompany rentalCompany = rentalCompanyRepository
                .findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Rental company not found: " + companyId));

        rentalCompany.addNewRentalBranch(
                RentalBranchService.rentalBranchPayloadToRentalBranch(rentalBranchPostPayload)
        );
    }

    @Transactional
    @Override
    public void removeRentalBranch(Long companyId, Long branchId) {
        RentalCompany rentalCompany = rentalCompanyRepository
                .findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Rental company not found: " + companyId));

        RentalBranch rentalBranch = rentalCompany.getRentalBranches().stream()
                .filter(branch -> Objects.equals(branch.getId(), branchId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Rental branch not found: " + branchId));

        rentalCompany.removeRentalBranch(rentalBranch);
    }

    private RentalCompanyDto rentalCompanyToRentalCompanyDto(RentalCompany rentalCompany) {
        return RentalCompanyDto.builder()
                .id(rentalCompany.getId())
                .name(rentalCompany.getName())
                .city(rentalCompany.getAddress().getCity())
                .street(rentalCompany.getAddress().getStreet())
                .zipCode(rentalCompany.getAddress().getZipCode())
                .buildingNumber(rentalCompany.getAddress().getBuildingNumber())
                .flatNumber(rentalCompany.getAddress().getFlatNumber())
                .email(rentalCompany.getEmail())
                .phoneNumbers(rentalCompany.getPhoneNumbers())
                .rentalBranches(
                        rentalCompany.getRentalBranches().stream()
                            .map(RentalBranchService::rentalBranchToRentalBranchDto)
                            .toList()
                )
                .build();
    }
}
