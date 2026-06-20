package com.car_rental_app.users.workers.employees;

import com.car_rental_app.adresses.Address;
import com.car_rental_app.cars.entities.*;
import com.car_rental_app.rentals.additionalFees.entities.AdditionalFee;
import com.car_rental_app.rentals.additionalFees.entities.FeeType;
import com.car_rental_app.rentals.entities.Rental;
import com.car_rental_app.rentals.entities.RentalStatus;
import com.car_rental_app.users.workers.employees.entities.Employee;
import com.car_rental_app.users.workers.entities.EmploymentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

class EmployeeTest {

    private Rental rental;
    private Coupe car;

    @BeforeEach
    void setUp() {
        car = Coupe.builder()
                .brand("BMW").model("4 Series").registrationNumber("WA1234A")
                .dateOfPurchase(LocalDate.of(2022, 1, 1))
                .status(CarStatus.AVAILABLE).isElectric(false)
                .gearbox(GearboxType.AUTOMATIC)
                .price(new BigDecimal("100.00")).isConvertible(false)
                .rentals(new ArrayList<>()).build();
        rental = Rental.builder()
                .dateFrom(LocalDate.of(2026, 8, 1)).dateTo(LocalDate.of(2026, 8, 6))
                .status(RentalStatus.RESERVED).car(car)
                .additionalFees(new ArrayList<>()).build();
    }

    @Test
    void calculateSalaryRating1Multiplies1point1() {

        assertThat(employee(1).calculateSalary()).isEqualByComparingTo("5500.00");
    }

    @Test
    void calculateSalaryRating5Multiplies1point5() {

        assertThat(employee(5).calculateSalary()).isEqualByComparingTo("7500.00");
    }

    @Test
    void processPickupChangesRentalStatus() {
        employee(3).processPickup(rental, RentalStatus.ACTIVE);

        assertThat(rental.getStatus()).isEqualTo(RentalStatus.ACTIVE);
    }

    @Test
    void processReturnChangesRentalStatusAndCarStatus() {
        employee(3).processReturn(rental, RentalStatus.COMPLETED, CarStatus.SERVICE, List.of());

        assertThat(rental.getStatus()).isEqualTo(RentalStatus.COMPLETED);
        assertThat(car.getStatus()).isEqualTo(CarStatus.SERVICE);
    }

    @Test
    void processReturnAddsFeesToRental() {
        AdditionalFee fee = AdditionalFee.builder()
                .feeType(FeeType.DAMAGE).amount(new BigDecimal("50.00"))
                .description("Small scratch").build();

        employee(3).processReturn(rental, RentalStatus.COMPLETED, CarStatus.AVAILABLE, List.of(fee));

        assertThat(rental.getAdditionalFees()).containsExactly(fee);
    }

    private Employee employee(int rating) {
        return Employee.builder()
                .firstName("Jan").lastName("Kowalski").pesel("44051401458")
                .birthDate(LocalDate.of(1990, 1, 1))
                .address(Address.builder().city("Warsaw").street("Main St")
                        .zipCode("00-001").buildingNumber("1").build())
                .email("jan@example.com").phoneNumber("+48123456789")
                .hireDate(LocalDate.of(2022, 1, 1))
                .employmentType(EmploymentType.FULL_TIME)
                .salary(new BigDecimal("5000.00")).performanceRating(rating).build();
    }
}
