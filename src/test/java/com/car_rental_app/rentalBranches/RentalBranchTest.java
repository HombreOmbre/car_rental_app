package com.car_rental_app.rentalBranches;

import com.car_rental_app.adresses.Address;
import com.car_rental_app.cars.entities.*;
import com.car_rental_app.rentalBranches.entities.RentalBranch;
import com.car_rental_app.users.workers.employees.entities.Employee;
import com.car_rental_app.users.workers.entities.EmploymentType;
import com.car_rental_app.users.workers.entities.Worker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

import static org.assertj.core.api.Assertions.*;

class RentalBranchTest {

    private RentalBranch branch;

    @BeforeEach
    void setUp() {
        branch = RentalBranch.builder()
                .branchCode("WAR-001")
                .openFrom(LocalTime.of(8, 0))
                .openTo(LocalTime.of(20, 0))
                .address(Address.builder()
                        .city("Warsaw").street("Main St")
                        .zipCode("00-001").buildingNumber("1").build())
                .cars(new ArrayList<>())
                .workers(new ArrayList<>())
                .build();
    }

    @Test
    void addCarCarAddedToList() {
        Coupe car = coupe();

        branch.addCar(car);

        assertThat(branch.getCars()).containsExactly(car);
    }

    @Test
    void addCarSetsBranchOnCar() {
        Coupe car = coupe();

        branch.addCar(car);

        assertThat(car.getRentalBranch()).isEqualTo(branch);
    }

    @Test
    void removeCarCarRemovedFromList() {
        Coupe car = coupe();
        branch.addCar(car);

        branch.removeCar(car);

        assertThat(branch.getCars()).isEmpty();
    }

    @Test
    void removeCarClearsBranchOnCar() {
        Coupe car = coupe();
        branch.addCar(car);

        branch.removeCar(car);

        assertThat(car.getRentalBranch()).isNull();
    }

    @Test
    void addWorkerWorkerAddedToList() {
        Worker worker = employee();

        branch.addWorker(worker);

        assertThat(branch.getWorkers()).containsExactly(worker);
    }

    @Test
    void addWorkerSetsBranchOnWorker() {
        Worker worker = employee();

        branch.addWorker(worker);

        assertThat(worker.getRentalBranch()).isEqualTo(branch);
    }

    @Test
    void removeWorkerWorkerRemovedFromList() {
        Worker worker = employee();
        branch.addWorker(worker);

        branch.removeWorker(worker);

        assertThat(branch.getWorkers()).isEmpty();
    }

    @Test
    void removeWorkerClearsBranchOnWorker() {
        Worker worker = employee();
        branch.addWorker(worker);

        branch.removeWorker(worker);

        assertThat(worker.getRentalBranch()).isNull();
    }

    private Coupe coupe() {
        return Coupe.builder()
                .brand("BMW").model("4 Series").registrationNumber("WA1234A")
                .dateOfPurchase(LocalDate.of(2022, 1, 1))
                .status(CarStatus.AVAILABLE).isElectric(false)
                .gearbox(GearboxType.AUTOMATIC)
                .price(new BigDecimal("200.00")).isConvertible(false).build();
    }

    private Worker employee() {
        return Employee.builder()
                .firstName("Jan").lastName("Kowalski").pesel("44051401458")
                .birthDate(LocalDate.of(1990, 1, 1))
                .address(Address.builder()
                        .city("Warsaw").street("Main St")
                        .zipCode("00-001").buildingNumber("1").build())
                .email("jan@example.com").phoneNumber("+48123456789")
                .hireDate(LocalDate.of(2022, 1, 1))
                .employmentType(EmploymentType.FULL_TIME)
                .salary(new BigDecimal("5000.00"))
                .performanceRating(3).build();
    }
}
