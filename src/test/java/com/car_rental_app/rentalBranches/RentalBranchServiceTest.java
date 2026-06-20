package com.car_rental_app.rentalBranches;

import com.car_rental_app.adresses.Address;
import com.car_rental_app.cars.dtos.CarDto;
import com.car_rental_app.cars.entities.*;
import com.car_rental_app.cars.payloads.CarPayload;
import com.car_rental_app.cars.payloads.CarType;
import com.car_rental_app.cars.service.CarService;
import com.car_rental_app.exceptions.ResourceNotFoundException;
import com.car_rental_app.rentalBranches.entities.RentalBranch;
import com.car_rental_app.rentalBranches.payloads.RentalBranchPostPayload;
import com.car_rental_app.rentalBranches.repositories.RentalBranchRepository;
import com.car_rental_app.rentalBranches.service.RentalBranchService;
import com.car_rental_app.users.workers.employees.entities.Employee;
import com.car_rental_app.users.workers.entities.EmploymentType;
import com.car_rental_app.users.workers.entities.Worker;
import com.car_rental_app.users.workers.payloads.WorkerPayload;
import com.car_rental_app.users.workers.payloads.WorkerType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RentalBranchServiceTest {

    @Mock
    private RentalBranchRepository rentalBranchRepository;

    @InjectMocks
    private RentalBranchService rentalBranchService;

    @Test
    void getAvailableCarsWhenBranchNotFoundThrowsResourceNotFoundException() {
        when(rentalBranchRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> rentalBranchService.getAvailableCars(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getAvailableCars() {
        Coupe car = coupe("WA1234A");
        RentalBranch branch = branchWith(new ArrayList<>(List.of(car)), new ArrayList<>());
        when(rentalBranchRepository.findById(1L)).thenReturn(Optional.of(branch));

        List<CarDto> result = rentalBranchService.getAvailableCars(1L);

        assertThat(result).containsExactly(CarService.carToCarDto(car));
    }

    @Test
    void addCarWhenBranchNotFoundThrowsResourceNotFoundException() {
        when(rentalBranchRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> rentalBranchService.addCar(1L, sedanPayload("WA1234A")))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void addCarWhenDuplicateRegistrationThrowsIllegalArgument() {
        RentalBranch branch = branchWith(new ArrayList<>(List.of(coupe("WA1234A"))), new ArrayList<>());
        when(rentalBranchRepository.findById(1L)).thenReturn(Optional.of(branch));

        assertThatThrownBy(() -> rentalBranchService.addCar(1L, sedanPayload("WA1234A")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("WA1234A");
    }

    @Test
    void addCarSuccessCarAddedToBranch() {
        RentalBranch branch = branchWith(new ArrayList<>(), new ArrayList<>());
        when(rentalBranchRepository.findById(1L)).thenReturn(Optional.of(branch));

        rentalBranchService.addCar(1L, sedanPayload("WA1234A"));

        assertThat(branch.getCars()).hasSize(1);
        assertThat(branch.getCars().get(0).getRegistrationNumber()).isEqualTo("WA1234A");
    }

    @Test
    void removeCarWhenBranchNotFoundThrowsResourceNotFoundException() {
        when(rentalBranchRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> rentalBranchService.removeCar(1L, "WA1234A"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void removeCarWhenCarNotFoundThrowsResourceNotFoundException() {
        RentalBranch branch = branchWith(new ArrayList<>(), new ArrayList<>());
        when(rentalBranchRepository.findById(1L)).thenReturn(Optional.of(branch));

        assertThatThrownBy(() -> rentalBranchService.removeCar(1L, "WA9999B"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void removeCarSuccessCarRemovedFromBranch() {
        Coupe car = coupe("WA1234A");
        RentalBranch branch = branchWith(new ArrayList<>(List.of(car)), new ArrayList<>());
        when(rentalBranchRepository.findById(1L)).thenReturn(Optional.of(branch));

        rentalBranchService.removeCar(1L, "WA1234A");

        assertThat(branch.getCars()).isEmpty();
    }

    @Test
    void addWorkerWhenBranchNotFoundThrowsResourceNotFoundException() {
        when(rentalBranchRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> rentalBranchService.addWorker(1L, employeePayload("44051401458")))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void addWorkerWhenDuplicatePeselThrowsIllegalArgument() {
        Worker existing = employeeWith("44051401458");
        RentalBranch branch = branchWith(new ArrayList<>(), new ArrayList<>(List.of(existing)));
        when(rentalBranchRepository.findById(1L)).thenReturn(Optional.of(branch));

        assertThatThrownBy(() -> rentalBranchService.addWorker(1L, employeePayload("44051401458")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("44051401458");
    }

    @Test
    void addWorkerSuccessWorkerAddedToBranch() {
        RentalBranch branch = branchWith(new ArrayList<>(), new ArrayList<>());
        when(rentalBranchRepository.findById(1L)).thenReturn(Optional.of(branch));

        rentalBranchService.addWorker(1L, employeePayload("44051401458"));

        assertThat(branch.getWorkers()).hasSize(1);
    }

    @Test
    void removeWorkerWhenBranchNotFoundThrowsResourceNotFoundException() {
        when(rentalBranchRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> rentalBranchService.removeWorker(1L, 99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void removeWorkerWhenWorkerNotFoundThrowsResourceNotFoundException() {
        RentalBranch branch = branchWith(new ArrayList<>(), new ArrayList<>());
        when(rentalBranchRepository.findById(1L)).thenReturn(Optional.of(branch));

        assertThatThrownBy(() -> rentalBranchService.removeWorker(1L, 99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void removeWorkerSuccessWorkerRemovedFromBranch() {
        Worker worker = employeeWith("44051401458");
        worker.setId(10L);
        RentalBranch branch = branchWith(new ArrayList<>(), new ArrayList<>(List.of(worker)));
        when(rentalBranchRepository.findById(1L)).thenReturn(Optional.of(branch));

        rentalBranchService.removeWorker(1L, 10L);

        assertThat(branch.getWorkers()).isEmpty();
    }

    @Test
    void rentalBranchPayloadToRentalBranchMapsFieldsCorrectly() {
        RentalBranchPostPayload payload = new RentalBranchPostPayload(
                "WAR-001", LocalTime.of(8, 0), LocalTime.of(20, 0),
                "Warsaw", "Main St", "00-001", "1", null
        );

        RentalBranch branch = RentalBranchService.rentalBranchPayloadToRentalBranch(payload);

        assertThat(branch.getBranchCode()).isEqualTo("WAR-001");
        assertThat(branch.getOpenFrom()).isEqualTo(LocalTime.of(8, 0));
        assertThat(branch.getOpenTo()).isEqualTo(LocalTime.of(20, 0));
        assertThat(branch.getAddress().getCity()).isEqualTo("Warsaw");
        assertThat(branch.getAddress().getZipCode()).isEqualTo("00-001");
    }

    private RentalBranch branchWith(List<Car> cars, List<Worker> workers) {
        return RentalBranch.builder()
                .branchCode("WAR-001")
                .openFrom(LocalTime.of(8, 0))
                .openTo(LocalTime.of(20, 0))
                .address(Address.builder()
                        .city("Warsaw").street("Main St")
                        .zipCode("00-001").buildingNumber("1").build())
                .cars(cars)
                .workers(workers)
                .build();
    }

    private Coupe coupe(String reg) {
        return Coupe.builder()
                .brand("BMW").model("4 Series").registrationNumber(reg)
                .dateOfPurchase(LocalDate.of(2022, 1, 1))
                .status(CarStatus.AVAILABLE).isElectric(false)
                .gearbox(GearboxType.AUTOMATIC)
                .price(new BigDecimal("200.00")).isConvertible(false).build();
    }

    private CarPayload sedanPayload(String reg) {
        CarPayload p = new CarPayload();
        p.setCarType(CarType.SEDAN);
        p.setRegistrationNumber(reg);
        p.setBrand("Mercedes");
        p.setModel("E-Class");
        p.setDateOfPurchase(LocalDate.of(2022, 1, 1));
        p.setStatus(CarStatus.AVAILABLE);
        p.setIsElectric(false);
        p.setGearbox(GearboxType.AUTOMATIC);
        p.setPrice(new BigDecimal("200.00"));
        p.setExecutiveLevel(3);
        return p;
    }

    private WorkerPayload employeePayload(String pesel) {
        WorkerPayload p = new WorkerPayload();
        p.setWorkerType(WorkerType.EMPLOYEE);
        p.setFirstName("Jan");
        p.setLastName("Kowalski");
        p.setPesel(pesel);
        p.setBirthDate(LocalDate.of(1990, 1, 1));
        p.setCity("Warsaw");
        p.setStreet("Main St");
        p.setZipCode("00-001");
        p.setBuildingNumber("1");
        p.setEmail("jan@example.com");
        p.setPhoneNumber("+48123456789");
        p.setHireDate(LocalDate.of(2022, 1, 1));
        p.setEmploymentType(EmploymentType.FULL_TIME);
        p.setSalary(new BigDecimal("5000.00"));
        p.setPerformanceRating(3);
        return p;
    }

    private Worker employeeWith(String pesel) {
        return Employee.builder()
                .firstName("Jan").lastName("Kowalski").pesel(pesel)
                .birthDate(LocalDate.of(1990, 1, 1))
                .address(Address.builder()
                        .city("Warsaw").street("Main St")
                        .zipCode("00-001").buildingNumber("1").build())
                .email("jan@example.com")
                .phoneNumber("+48123456789")
                .hireDate(LocalDate.of(2022, 1, 1))
                .employmentType(EmploymentType.FULL_TIME)
                .salary(new BigDecimal("5000.00"))
                .performanceRating(3).build();
    }
}
