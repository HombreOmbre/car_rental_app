package com.car_rental_app.users.clients.service;

import com.car_rental_app.rentals.dtos.RentalDto;
import com.car_rental_app.users.clients.dtos.ClientDto;
import com.car_rental_app.users.clients.payloads.ClientPayload;

import java.util.List;

public interface IClientService {
    ClientDto getClientById(Long clientId);
    ClientDto registerClient(ClientPayload clientPayload);
    List<RentalDto> getRentalHistory(Long clientId);
}
