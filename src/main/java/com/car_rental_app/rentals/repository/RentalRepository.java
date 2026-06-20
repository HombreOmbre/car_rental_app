package com.car_rental_app.rentals.repository;

import com.car_rental_app.rentals.entities.Rental;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RentalRepository
    extends JpaRepository<Rental, Long> {
}
