package com.car_rental_app.cars.payloads;

import com.car_rental_app.cars.entities.CarStatus;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarStatusPayload {
    @NotBlank(message = "Registration number cannot be null or blank.")
    @Pattern(regexp = "^[A-Z]{2,3}[0-9]{4,5}$|^[A-Z]{2,3}[0-9]{4}[A-Z]$")
    private String registrationNumber;

    @NotNull(message = "Car status is required.")
    @Enumerated(EnumType.STRING)
    private CarStatus status;
}
