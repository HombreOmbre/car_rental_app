package com.car_rental_app.cars.controller;

import com.car_rental_app.cars.payloads.CarStatusPayload;
import com.car_rental_app.cars.service.ICarService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/cars")
public class CarController {

    private final ICarService carService;

    public CarController(ICarService carService) {
        this.carService = carService;
    }

    @PutMapping("/{carId}/")
    public void changeCarStatus(
            @PathVariable Long carId,
            @RequestBody @Valid CarStatusPayload carStatusPayload
    ) {
        carService.changeCarStatus(carId, carStatusPayload);
    }
}
