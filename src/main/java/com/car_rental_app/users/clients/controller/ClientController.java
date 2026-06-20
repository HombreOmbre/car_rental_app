package com.car_rental_app.users.clients.controller;

import com.car_rental_app.rentals.dtos.RentalDto;
import com.car_rental_app.users.clients.dtos.ClientDto;
import com.car_rental_app.users.clients.payloads.ClientPayload;
import com.car_rental_app.users.clients.service.IClientService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("api/v1/clients")
public class ClientController {
    private final IClientService clientService;

    public ClientController(IClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping("/{clientId}")
    public ResponseEntity<ClientDto> getClientById(
            @PathVariable Long clientId
    ) {
        return ResponseEntity.ok().body(clientService.getClientById(clientId));
    }

    @GetMapping("/{clientId}/rentals/")
    public ResponseEntity<List<RentalDto>> getAllUserRentals(
            @PathVariable Long clientId
    ) {
        return ResponseEntity.ok().body(clientService.getRentalHistory(clientId));
    }

    @PostMapping
    public ResponseEntity<ClientDto> addNewClient(
            @RequestBody @Valid ClientPayload clientPayload
    ) {
        ClientDto created = clientService.registerClient(clientPayload);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }
}
