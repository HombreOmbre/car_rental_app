package com.car_rental_app.cars.dtos;

import com.car_rental_app.cars.entities.CarStatus;
import com.car_rental_app.cars.entities.GearboxType;
import com.car_rental_app.cars.entities.OffRoadLevel;
import com.car_rental_app.cars.payloads.CarType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CarDto {
    private Long id;
    private CarType carType;
    private String registrationNumber;
    private String brand;
    private String model;
    private CarStatus status;
    private Boolean isElectric;
    private GearboxType gearbox;
    private BigDecimal price;
    private Integer executiveLevel;
    private OffRoadLevel offRoadLevel;
    private Double maxLoadWeight;
    private Boolean isConvertible;
}
