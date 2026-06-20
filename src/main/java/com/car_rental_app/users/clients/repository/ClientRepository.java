package com.car_rental_app.users.clients.repository;

import com.car_rental_app.users.clients.entities.Client;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientRepository
    extends JpaRepository<Client, Long> {
    boolean existsByPesel(String pesel);
    boolean existsByEmail(String email);
}
