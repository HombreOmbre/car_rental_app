package com.car_rental_app.cars.repository;


import com.car_rental_app.cars.entities.Car;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarRepository
    extends JpaRepository<Car, Long> {
}
