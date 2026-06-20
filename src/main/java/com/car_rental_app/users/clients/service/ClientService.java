package com.car_rental_app.users.clients.service;

import com.car_rental_app.adresses.Address;
import com.car_rental_app.exceptions.ResourceNotFoundException;
import com.car_rental_app.rentals.dtos.RentalDto;
import com.car_rental_app.rentals.services.RentalService;
import com.car_rental_app.users.clients.dtos.ClientDto;
import com.car_rental_app.users.clients.entities.Client;
import com.car_rental_app.users.clients.payloads.ClientPayload;
import com.car_rental_app.users.clients.repository.ClientRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClientService
    implements IClientService {

    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Override
    public ClientDto getClientById(Long clientId) {
        return clientRepository
                .findById(clientId)
                .map(ClientService::clientToClientDto)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found: " + clientId));
    }

    @Transactional
    @Override
    public ClientDto registerClient(ClientPayload clientPayload) {
        if (clientRepository.existsByPesel(clientPayload.getPesel())) {
            throw new IllegalArgumentException("User with the same pesel already exists.");
        }

        if (clientRepository.existsByEmail(clientPayload.getEmail())) {
            throw new IllegalArgumentException("User with the same email already exists.");
        }

        Client createdClient = clientRepository.save(clientPayloadToClient(clientPayload));

        return ClientService.clientToClientDto(createdClient);
    }

    @Override
    public List<RentalDto> getRentalHistory(Long clientId) {
        Client client = clientRepository
                .findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found: " + clientId));


        return client.getRentals().stream().map(RentalService::rentalToRentalDto).toList();
    }

    public static ClientDto clientToClientDto(Client client) {
        return ClientDto.builder()
                .id(client.getId())
                .firstName(client.getFirstName())
                .secondName(client.getSecondName())
                .lastName(client.getLastName())
                .birthDate(client.getBirthDate())
                .city(client.getAddress().getCity())
                .street(client.getAddress().getStreet())
                .zipCode(client.getAddress().getZipCode())
                .buildingNumber(client.getAddress().getBuildingNumber())
                .flatNumber(client.getAddress().getFlatNumber())
                .email(client.getEmail())
                .phoneNumber(client.getPhoneNumber())
                .build();
    }

    private Client clientPayloadToClient(ClientPayload clientPayload) {
        return Client.builder()
                .firstName(clientPayload.getFirstName())
                .secondName(clientPayload.getSecondName())
                .lastName(clientPayload.getLastName())
                .pesel(clientPayload.getPesel())
                .birthDate(clientPayload.getBirthDate())
                .address(Address.builder()
                        .city(clientPayload.getCity())
                        .street(clientPayload.getStreet())
                        .zipCode(clientPayload.getZipCode())
                        .buildingNumber(clientPayload.getBuildingNumber())
                        .flatNumber(clientPayload.getFlatNumber())
                        .build())
                .email(clientPayload.getEmail())
                .phoneNumber(clientPayload.getPhoneNumber())
                .drivingLicenceExpiryDate(clientPayload.getDrivingLicenceExpiryDate())
                .build();
    }

}
