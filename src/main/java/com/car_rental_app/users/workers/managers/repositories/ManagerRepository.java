package com.car_rental_app.users.workers.managers.repositories;

import com.car_rental_app.users.workers.managers.entities.Manager;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ManagerRepository
    extends JpaRepository<Manager, Long> {
}
