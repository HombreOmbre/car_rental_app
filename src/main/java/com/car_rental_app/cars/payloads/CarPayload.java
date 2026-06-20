package com.car_rental_app.cars.payloads;

import com.car_rental_app.cars.entities.CarStatus;
import com.car_rental_app.cars.entities.GearboxType;
import com.car_rental_app.cars.entities.OffRoadLevel;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CarPayload {

    @NotNull
    @Enumerated(EnumType.STRING)
    private CarType carType;

    @NotBlank(message = "Registration number cannot be null or blank.")
    @Pattern(regexp = "^[A-Z]{2,3}[0-9]{4,5}$|^[A-Z]{2,3}[0-9]{4}[A-Z]$")
    private String registrationNumber;

    @NotBlank(message = "Brand name cannot be null or blank.")
    @Size(max = 50, message = "Max length of car brand is 50.")
    private String brand;

    @NotBlank(message = "Model of the car cannot be null or blank.")
    @Size(max = 50, message = "Max length of car model is 50.")
    private String model;

    @NotNull(message = "Date of purchase cannot be null.")
    private LocalDate dateOfPurchase;

    @NotNull
    @Enumerated(EnumType.STRING)
    private CarStatus status;

    @NotNull(message = "IsElectric cannot be null.")
    private Boolean isElectric;

    @NotNull(message = "Gearbox type cannot be null.")
    @Enumerated(EnumType.STRING)
    private GearboxType gearbox;

    @NotNull
    @Column(name = "price", nullable = false)
    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal price;

    private Integer executiveLevel;

    private OffRoadLevel offRoadLevel;

    private Double maxLoadWeight;

    private Boolean isConvertible;
}
