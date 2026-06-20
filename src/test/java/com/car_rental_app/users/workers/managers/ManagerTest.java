package com.car_rental_app.users.workers.managers;

import com.car_rental_app.adresses.Address;
import com.car_rental_app.users.workers.entities.EmploymentType;
import com.car_rental_app.users.workers.managers.entities.Manager;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;

class ManagerTest {

    @Test
    void calculateSalaryAddsBonus15Percent() {
        Manager manager = Manager.builder()
                .firstName("Jan").lastName("Kowalski").pesel("44051401458")
                .birthDate(LocalDate.of(1990, 1, 1))
                .address(Address.builder().city("Warsaw").street("Main St")
                        .zipCode("00-001").buildingNumber("1").build())
                .email("jan@example.com").phoneNumber("+48123456789")
                .hireDate(LocalDate.of(2022, 1, 1))
                .employmentType(EmploymentType.FULL_TIME)
                .salary(new BigDecimal("5000.00")).build();

        assertThat(manager.calculateSalary()).isEqualByComparingTo("5750.00");
    }
}
