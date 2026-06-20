package com.car_rental_app.rentalCompanies.repository;

import com.car_rental_app.rentalCompanies.entities.RentalCompany;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RentalCompanyRepository
    extends JpaRepository<RentalCompany, Long> {
}
