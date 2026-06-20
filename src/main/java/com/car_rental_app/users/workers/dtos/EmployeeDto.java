package com.car_rental_app.users.workers.dtos;

import com.car_rental_app.users.workers.entities.EmploymentType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
public class EmployeeDto {
    private Long id;
    private String firstName;
    private String secondName;
    private String lastName;
    private String pesel;
    private LocalDate birthDate;
    private String city;
    private String street;
    private String zipCode;
    private String buildingNumber;
    private String flatNumber;
    private String email;
    private String phoneNumber;
    private LocalDate hireDate;
    private EmploymentType employmentType;
    private BigDecimal salary;
    private Integer performanceRating;
}
