package com.car_rental_app.rentalBranches.repositories;

import com.car_rental_app.rentalBranches.entities.RentalBranch;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RentalBranchRepository
    extends JpaRepository<RentalBranch, Long> { }
