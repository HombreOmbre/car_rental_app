package com.car_rental_app.rentalCompanies;

import com.car_rental_app.adresses.Address;
import com.car_rental_app.exceptions.ResourceNotFoundException;
import com.car_rental_app.rentalBranches.entities.RentalBranch;
import com.car_rental_app.rentalBranches.payloads.RentalBranchPostPayload;
import com.car_rental_app.rentalCompanies.dtos.RentalCompanyDto;
import com.car_rental_app.rentalCompanies.entities.RentalCompany;
import com.car_rental_app.rentalCompanies.repository.RentalCompanyRepository;
import com.car_rental_app.rentalCompanies.service.RentalCompanyService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RentalCompanyServiceTest {

    @Mock
    private RentalCompanyRepository rentalCompanyRepository;

    @InjectMocks
    private RentalCompanyService rentalCompanyService;

    @Test
    void getAllRentalCompanies() {
        when(rentalCompanyRepository.findAll()).thenReturn(List.of(company()));

        List<RentalCompanyDto> result = rentalCompanyService.getAllRentalCompanies();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("FastCar");
        assertThat(result.get(0).getCity()).isEqualTo("Warsaw");
    }

    @Test
    void addRentalBranchWhenCompanyNotFoundThrowsResourceNotFoundException() {
        when(rentalCompanyRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> rentalCompanyService.addRentalBranch(1L, branchPayload()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void addRentalBranchSuccessBranchAddedToCompany() {
        RentalCompany company = company();
        when(rentalCompanyRepository.findById(1L)).thenReturn(Optional.of(company));

        rentalCompanyService.addRentalBranch(1L, branchPayload());

        assertThat(company.getRentalBranches()).hasSize(1);
        assertThat(company.getRentalBranches().get(0).getBranchCode()).isEqualTo("WAR-001");
    }

    @Test
    void removeRentalBranchWhenCompanyNotFoundThrowsResourceNotFoundException() {
        when(rentalCompanyRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> rentalCompanyService.removeRentalBranch(1L, 5L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void removeRentalBranchWhenBranchNotFoundThrowsResourceNotFoundException() {
        RentalCompany company = company();
        when(rentalCompanyRepository.findById(1L)).thenReturn(Optional.of(company));

        assertThatThrownBy(() -> rentalCompanyService.removeRentalBranch(1L, 99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void removeRentalBranchSuccessBranchRemovedFromCompany() {
        RentalBranch branch = branch();
        branch.setId(5L);
        RentalCompany company = company();
        company.addNewRentalBranch(branch);
        when(rentalCompanyRepository.findById(1L)).thenReturn(Optional.of(company));

        rentalCompanyService.removeRentalBranch(1L, 5L);

        assertThat(company.getRentalBranches()).isEmpty();
    }

    private RentalCompany company() {
        return RentalCompany.builder()
                .name("FastCar")
                .NIP("5252344078")
                .address(Address.builder()
                        .city("Warsaw").street("Main St")
                        .zipCode("00-001").buildingNumber("1").build())
                .email("info@fastcar.pl")
                .phoneNumbers(new ArrayList<>(List.of("+48123456789")))
                .rentalBranches(new ArrayList<>())
                .build();
    }

    private RentalBranch branch() {
        return RentalBranch.builder()
                .branchCode("WAR-001")
                .openFrom(LocalTime.of(8, 0))
                .openTo(LocalTime.of(20, 0))
                .address(Address.builder()
                        .city("Warsaw").street("Main St")
                        .zipCode("00-001").buildingNumber("1").build())
                .cars(new ArrayList<>())
                .workers(new ArrayList<>())
                .rentalPickups(new ArrayList<>())
                .rentalReturns(new ArrayList<>())
                .build();
    }

    private RentalBranchPostPayload branchPayload() {
        return new RentalBranchPostPayload(
                "WAR-001", LocalTime.of(8, 0), LocalTime.of(20, 0),
                "Warsaw", "Main St", "00-001", "1", null
        );
    }
}
