package com.car_rental_app.rentals.additionalFees.repositories;

import com.car_rental_app.rentals.additionalFees.entities.AdditionalFee;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdditionalFeeRepository
    extends JpaRepository<AdditionalFee, Long> {
}
