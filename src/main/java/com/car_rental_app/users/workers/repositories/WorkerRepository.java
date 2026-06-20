package com.car_rental_app.users.workers.repositories;

import com.car_rental_app.users.workers.entities.Worker;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkerRepository
    extends JpaRepository<Worker, Long> {
}
