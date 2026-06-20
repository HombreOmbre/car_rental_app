package com.car_rental_app.cars.service;

import com.car_rental_app.cars.payloads.CarStatusPayload;

public interface ICarService {
    void changeCarStatus(Long carId, CarStatusPayload carStatusPayload);
}
