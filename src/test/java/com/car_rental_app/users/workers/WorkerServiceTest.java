package com.car_rental_app.users.workers;

import com.car_rental_app.adresses.Address;
import com.car_rental_app.exceptions.ResourceNotFoundException;
import com.car_rental_app.rentalBranches.entities.RentalBranch;
import com.car_rental_app.rentalBranches.repositories.RentalBranchRepository;
import com.car_rental_app.users.workers.dtos.EmployeeDto;
import com.car_rental_app.users.workers.dtos.ManagerDto;
import com.car_rental_app.users.workers.employees.entities.Employee;
import com.car_rental_app.users.workers.entities.EmploymentType;
import com.car_rental_app.users.workers.entities.Worker;
import com.car_rental_app.users.workers.managers.entities.Manager;
import com.car_rental_app.users.workers.payloads.DemotePayload;
import com.car_rental_app.users.workers.payloads.PromotePayload;
import com.car_rental_app.users.workers.payloads.WorkerPayload;
import com.car_rental_app.users.workers.payloads.WorkerType;
import com.car_rental_app.users.workers.repositories.WorkerRepository;
import com.car_rental_app.users.workers.services.WorkerService;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WorkerServiceTest {

    @Mock private WorkerRepository workerRepository;
    @Mock private RentalBranchRepository rentalBranchRepository;
    @InjectMocks private WorkerService workerService;

    @Test
    void promoteEmployeeWhenBranchNotFoundThrowsResourceNotFoundException() {
        when(rentalBranchRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> workerService.promoteEmployee(promotePayload(10L)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void promoteEmployeeWhenEmployeeNotFoundThrowsResourceNotFoundException() {
        RentalBranch branch = emptyBranch();
        when(rentalBranchRepository.findById(1L)).thenReturn(Optional.of(branch));

        assertThatThrownBy(() -> workerService.promoteEmployee(promotePayload(99L)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void promoteEmployeeSuccess() {
        Employee employee = employee();
        employee.setId(10L);
        when(rentalBranchRepository.findById(1L)).thenReturn(Optional.of(branchWith(employee)));
        when(workerRepository.save(any(Manager.class))).thenReturn(manager());

        ManagerDto result = workerService.promoteEmployee(promotePayload(10L));

        assertThat(result.getFirstName()).isEqualTo("Jan");
        verify(workerRepository).delete(employee);
    }

    @Test
    void demoteManagerWhenBranchNotFoundThrowsResourceNotFoundException() {
        when(rentalBranchRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> workerService.demoteManager(demotePayload(20L)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void demoteManagerWhenManagerNotFoundThrowsResourceNotFoundException() {
        when(rentalBranchRepository.findById(1L)).thenReturn(Optional.of(emptyBranch()));

        assertThatThrownBy(() -> workerService.demoteManager(demotePayload(99L)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void demoteManagerSuccess() {
        Manager mgr = manager();
        mgr.setId(20L);
        when(rentalBranchRepository.findById(1L)).thenReturn(Optional.of(branchWith(mgr)));
        when(workerRepository.save(any(Employee.class))).thenReturn(employee());

        EmployeeDto result = workerService.demoteManager(demotePayload(20L));

        assertThat(result.getFirstName()).isEqualTo("Jan");
        verify(workerRepository).delete(mgr);
    }

    @Test
    void workerPayloadToWorkerEmployeeNullPerformanceRatingThrowsIllegalArgument() {
        WorkerPayload p = workerPayload(WorkerType.EMPLOYEE);
        p.setPerformanceRating(null);

        assertThatThrownBy(() -> WorkerService.workerPayloadToWorker(p))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Performance rating is required");
    }

    @Test
    void workerPayloadToWorkerEmployeeRatingOutOfRangeThrowsIllegalArgument() {
        WorkerPayload p = workerPayload(WorkerType.EMPLOYEE);
        p.setPerformanceRating(6);

        assertThatThrownBy(() -> WorkerService.workerPayloadToWorker(p))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("between 1 and 5");
    }

    @Test
    void workerPayloadToWorkerEmployeeValid() {
        WorkerPayload p = workerPayload(WorkerType.EMPLOYEE);
        p.setPerformanceRating(3);

        Worker result = WorkerService.workerPayloadToWorker(p);

        assertThat(result).isInstanceOf(Employee.class);
        assertThat(((Employee) result).getPerformanceRating()).isEqualTo(3);
    }

    @Test
    void workerPayloadToWorkerManagerValid() {
        WorkerPayload p = workerPayload(WorkerType.MANAGER);

        Worker result = WorkerService.workerPayloadToWorker(p);

        assertThat(result).isInstanceOf(Manager.class);
    }

    private Address address() {
        return Address.builder().city("Warsaw").street("Main St")
                .zipCode("00-001").buildingNumber("1").build();
    }

    private Employee employee() {
        return Employee.builder()
                .firstName("Jan").lastName("Kowalski").pesel("44051401458")
                .birthDate(LocalDate.of(1990, 1, 1)).address(address())
                .email("jan@example.com").phoneNumber("+48123456789")
                .hireDate(LocalDate.of(2022, 1, 1))
                .employmentType(EmploymentType.FULL_TIME)
                .salary(new BigDecimal("5000.00")).performanceRating(3).build();
    }

    private Manager manager() {
        return Manager.builder()
                .firstName("Jan").lastName("Kowalski").pesel("44051401458")
                .birthDate(LocalDate.of(1990, 1, 1)).address(address())
                .email("jan@example.com").phoneNumber("+48123456789")
                .hireDate(LocalDate.of(2022, 1, 1))
                .employmentType(EmploymentType.FULL_TIME)
                .salary(new BigDecimal("5000.00")).build();
    }

    private RentalBranch emptyBranch() {
        return RentalBranch.builder().branchCode("WAR-001")
                .workers(new ArrayList<>()).cars(new ArrayList<>())
                .rentalPickups(new ArrayList<>()).rentalReturns(new ArrayList<>()).build();
    }

    private RentalBranch branchWith(Worker worker) {
        return RentalBranch.builder().branchCode("WAR-001")
                .workers(new ArrayList<>(List.of(worker))).cars(new ArrayList<>())
                .rentalPickups(new ArrayList<>()).rentalReturns(new ArrayList<>()).build();
    }

    private PromotePayload promotePayload(Long employeeId) {
        PromotePayload p = new PromotePayload();
        p.setEmployeeId(employeeId); p.setPesel("44051401458"); p.setRentalBranchId(1L);
        return p;
    }

    private DemotePayload demotePayload(Long managerId) {
        DemotePayload p = new DemotePayload();
        p.setManagerId(managerId); p.setPesel("44051401458");
        p.setRentalBranchId(1L); p.setPerformanceRating(3);
        return p;
    }

    private WorkerPayload workerPayload(WorkerType type) {
        WorkerPayload p = new WorkerPayload();
        p.setWorkerType(type);
        p.setFirstName("Jan"); p.setLastName("Kowalski"); p.setPesel("44051401458");
        p.setBirthDate(LocalDate.of(1990, 1, 1));
        p.setCity("Warsaw"); p.setStreet("Main St"); p.setZipCode("00-001"); p.setBuildingNumber("1");
        p.setEmail("jan@example.com"); p.setPhoneNumber("+48123456789");
        p.setHireDate(LocalDate.of(2022, 1, 1));
        p.setEmploymentType(EmploymentType.FULL_TIME);
        p.setSalary(new BigDecimal("5000.00"));
        return p;
    }
}
