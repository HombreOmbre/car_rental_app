package com.car_rental_app.users.workers.employees;

import com.car_rental_app.adresses.Address;
import com.car_rental_app.exceptions.ResourceNotFoundException;
import com.car_rental_app.rentalBranches.entities.RentalBranch;
import com.car_rental_app.rentals.entities.Rental;
import com.car_rental_app.rentals.entities.RentalStatus;
import com.car_rental_app.users.workers.employees.entities.Employee;
import com.car_rental_app.users.workers.employees.payloads.PickupRentalPayload;
import com.car_rental_app.users.workers.employees.payloads.ReturnRentalPayload;
import com.car_rental_app.users.workers.employees.repository.EmployeeRepository;
import com.car_rental_app.users.workers.employees.services.EmployeeService;
import com.car_rental_app.users.workers.entities.EmploymentType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock private EmployeeRepository employeeRepository;
    @InjectMocks private EmployeeService employeeService;

    @Test
    void processPickupWhenWrongStatusThrowsIllegalArgument() {
        PickupRentalPayload p = pickupPayload(RentalStatus.RESERVED);

        assertThatThrownBy(() -> employeeService.processPickup(1L, p))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Wrong rental status");
    }

    @Test
    void processPickupWhenEmployeeNotFoundThrowsResourceNotFoundException() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.processPickup(1L, pickupPayload(RentalStatus.ACTIVE)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void processPickupWhenWrongBranchCodeThrowsIllegalArgument() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employeeInBranch("WAR-001", new ArrayList<>())));
        PickupRentalPayload p = pickupPayload(RentalStatus.ACTIVE);
        p.setBranchCode("GDA-001");

        assertThatThrownBy(() -> employeeService.processPickup(1L, p))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Wrong branch code");
    }

    @Test
    void processPickupWhenRentalNotInBranchThrowsIllegalArgument() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employeeInBranch("WAR-001", new ArrayList<>())));

        assertThatThrownBy(() -> employeeService.processPickup(1L, pickupPayload(RentalStatus.ACTIVE)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("no such rental");
    }

    @Test
    void processPickupWhenRentalAlreadyCancelledThrowsIllegalArgument() {
        Rental cancelled = Rental.builder().id(5L).status(RentalStatus.CANCELLED)
                .dateFrom(LocalDate.of(2026, 8, 1)).dateTo(LocalDate.of(2026, 8, 5))
                .additionalFees(new ArrayList<>()).build();
        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employeeInBranch("WAR-001", new ArrayList<>(List.of(cancelled)))));

        assertThatThrownBy(() -> employeeService.processPickup(1L, pickupPayload(RentalStatus.ACTIVE)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("already cancelled");
    }

    @Test
    void processReturnWhenWrongStatusThrowsIllegalArgument() {
        ReturnRentalPayload p = returnPayload(RentalStatus.ACTIVE);

        assertThatThrownBy(() -> employeeService.processReturn(1L, p))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Wrong rental status");
    }

    @Test
    void processReturnWhenEmployeeNotFoundThrowsResourceNotFoundException() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.processReturn(1L, returnPayload(RentalStatus.COMPLETED)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    private Employee employeeInBranch(String branchCode, List<Rental> pickups) {
        RentalBranch branch = RentalBranch.builder()
                .branchCode(branchCode)
                .workers(new ArrayList<>()).cars(new ArrayList<>())
                .rentalPickups(pickups).rentalReturns(new ArrayList<>())
                .build();
        return Employee.builder()
                .firstName("Jan").lastName("Kowalski").pesel("44051401458")
                .birthDate(LocalDate.of(1990, 1, 1))
                .address(Address.builder().city("Warsaw").street("Main St")
                        .zipCode("00-001").buildingNumber("1").build())
                .email("jan@example.com").phoneNumber("+48123456789")
                .hireDate(LocalDate.of(2022, 1, 1))
                .employmentType(EmploymentType.FULL_TIME)
                .salary(new BigDecimal("5000.00")).performanceRating(3)
                .rentalBranch(branch).build();
    }

    private PickupRentalPayload pickupPayload(RentalStatus status) {
        PickupRentalPayload p = new PickupRentalPayload();
        p.setRentalId(5L); p.setBranchCode("WAR-001"); p.setStatus(status);
        return p;
    }

    private ReturnRentalPayload returnPayload(RentalStatus status) {
        ReturnRentalPayload p = new ReturnRentalPayload();
        p.setRentalId(5L); p.setBranchCode("WAR-001"); p.setStatus(status);
        p.setCarStatus(com.car_rental_app.cars.entities.CarStatus.AVAILABLE);
        p.setFees(List.of());
        return p;
    }
}
