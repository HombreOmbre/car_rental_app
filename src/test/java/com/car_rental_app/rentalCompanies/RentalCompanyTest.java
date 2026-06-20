package com.car_rental_app.rentalCompanies;

import com.car_rental_app.adresses.Address;
import com.car_rental_app.rentalBranches.entities.RentalBranch;
import com.car_rental_app.rentalCompanies.entities.RentalCompany;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.ArrayList;

import static org.assertj.core.api.Assertions.*;

class RentalCompanyTest {

    private RentalCompany company;

    @BeforeEach
    void setUp() {
        company = RentalCompany.builder()
                .name("FastCar")
                .NIP("5252344078")
                .address(Address.builder()
                        .city("Warsaw").street("Main St")
                        .zipCode("00-001").buildingNumber("1").build())
                .email("info@fastcar.pl")
                .phoneNumbers(new ArrayList<>())
                .rentalBranches(new ArrayList<>())
                .build();
    }

    @Test
    void addNewRentalBranchBranchAddedToList() {
        RentalBranch branch = branch();

        company.addNewRentalBranch(branch);

        assertThat(company.getRentalBranches()).containsExactly(branch);
    }

    @Test
    void addNewRentalBranchSetsCompanyOnBranch() {
        RentalBranch branch = branch();

        company.addNewRentalBranch(branch);

        assertThat(branch.getRentalCompany()).isEqualTo(company);
    }

    @Test
    void removeRentalBranchBranchRemovedFromList() {
        RentalBranch branch = branch();
        company.addNewRentalBranch(branch);

        company.removeRentalBranch(branch);

        assertThat(company.getRentalBranches()).isEmpty();
    }

    @Test
    void removeRentalBranchClearsCompanyOnBranch() {
        RentalBranch branch = branch();
        company.addNewRentalBranch(branch);

        company.removeRentalBranch(branch);

        assertThat(branch.getRentalCompany()).isNull();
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
}
