package com.car_rental_app.users.workers.employees.repository;

import com.car_rental_app.users.workers.employees.entities.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository
    extends JpaRepository<Employee, Long> {
}
