package com.car_rental_app.users.workers.payloads;

import com.car_rental_app.users.workers.entities.EmploymentType;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.pl.PESEL;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WorkerPayload {
    @NotNull
    @Enumerated(EnumType.STRING)
    private WorkerType workerType;

    @NotBlank(message = "First name cannot be null or blank.")
    @Size(max = 50, message = "Too long first name.")
    private String firstName;

    private String secondName;

    @NotBlank(message = "Last name cannot be null or empty.")
    @Size(max = 50, message = "Too long last name.")
    private String lastName;

    @PESEL(message = "Pesel is not valid.")
    private String pesel;

    @NotNull(message = "Birth date cannot be null.")
    @Past(message = "Birth date must be in the past.")
    private LocalDate birthDate;

    @NotBlank(message = "City name cannot be null or blank")
    @Size(max = 50, message = "City name is too long. Max length is 50.")
    private String city;

    @NotBlank(message = "Street name cannot be null or blank")
    @Size(max = 50, message = "Street name is too long. Max length is 50.")
    private String street;

    @NotBlank(message = "Zip code name cannot be null or blank")
    @Size(max = 6, message = "Zip code is too long")
    @Pattern(regexp = "^\\d{2}-\\d{3}$", message = "Wrong zip code pattern, try: \"00-100\"")
    private String zipCode;

    @NotBlank(message = "Building number cannot be null or blank")
    @Size(max = 6, message = "Building number is too long")
    @Pattern(regexp = "^\\d+\\D?$", message = "Wrong building number pattern")
    private String buildingNumber;

    @Size(max = 6, message = "Flat number is too long")
    @Pattern(regexp = "^\\d+$", message = "Wrong building number pattern")
    private String flatNumber;

    @NotNull(message = "Email cannot be null.")
    @Email(message = "Wrong email address.")
    private String email;

    @NotNull(message = "Phone number cannot be null.")
    @Pattern(regexp = "^\\+48\\d{9}$", message = "Wrong pattern. Try: +48123456789 .")
    private String phoneNumber;

    @NotNull(message = "Hire date cannot be null.")
    private LocalDate hireDate;

    @NotNull(message = "Employment type cannot be null.")
    @Enumerated(EnumType.STRING)
    private EmploymentType employmentType;

    @NotNull
    @DecimalMin(value = "0.0", message = "Salary must be greater than 0.")
    private BigDecimal salary;

    private Integer performanceRating;
}
