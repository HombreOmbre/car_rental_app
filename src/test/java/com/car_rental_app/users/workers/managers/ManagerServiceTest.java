package com.car_rental_app.users.workers.managers;

import com.car_rental_app.adresses.Address;
import com.car_rental_app.exceptions.ResourceNotFoundException;
import com.car_rental_app.rentalBranches.entities.RentalBranch;
import com.car_rental_app.users.workers.entities.EmploymentType;
import com.car_rental_app.users.workers.managers.dtos.ReportDto;
import com.car_rental_app.users.workers.managers.entities.Manager;
import com.car_rental_app.users.workers.managers.repositories.ManagerRepository;
import com.car_rental_app.users.workers.managers.services.ManagerService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ManagerServiceTest {

    @Mock private ManagerRepository managerRepository;
    @InjectMocks private ManagerService managerService;

    @Test
    void generateReportWhenManagerNotFoundThrowsResourceNotFoundException() {
        when(managerRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> managerService.generateReport(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void generateReportSuccess() {
        RentalBranch branch = RentalBranch.builder()
                .branchCode("WAR-001")
                .workers(new ArrayList<>()).cars(new ArrayList<>())
                .rentalPickups(new ArrayList<>()).rentalReturns(new ArrayList<>())
                .build();
        Manager manager = Manager.builder()
                .firstName("Jan").lastName("Kowalski").pesel("44051401458")
                .birthDate(LocalDate.of(1990, 1, 1))
                .address(Address.builder().city("Warsaw").street("Main St")
                        .zipCode("00-001").buildingNumber("1").build())
                .email("jan@example.com").phoneNumber("+48123456789")
                .hireDate(LocalDate.of(2022, 1, 1))
                .employmentType(EmploymentType.FULL_TIME)
                .salary(new BigDecimal("5000.00")).rentalBranch(branch).build();
        when(managerRepository.findById(1L)).thenReturn(Optional.of(manager));

        ReportDto result = managerService.generateReport(1L);

        assertThat(result.getBranchCode()).isEqualTo("WAR-001");
        assertThat(result.getWorkerCount()).isEqualTo(0);
        assertThat(result.getCarCount()).isEqualTo(0);
        assertThat(result.getPickupCount()).isEqualTo(0);
        assertThat(result.getReturnCount()).isEqualTo(0);
    }
}
