package com.car_rental_app.users.clients;

import com.car_rental_app.adresses.Address;
import com.car_rental_app.exceptions.ResourceNotFoundException;
import com.car_rental_app.users.clients.dtos.ClientDto;
import com.car_rental_app.users.clients.entities.Client;
import com.car_rental_app.users.clients.payloads.ClientPayload;
import com.car_rental_app.users.clients.repository.ClientRepository;
import com.car_rental_app.users.clients.service.ClientService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock private ClientRepository clientRepository;
    @InjectMocks private ClientService clientService;

    @Test
    void getClientByIdWhenNotFoundThrowsResourceNotFoundException() {
        when(clientRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clientService.getClientById(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getClientByIdSuccess() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client()));

        ClientDto result = clientService.getClientById(1L);

        assertThat(result.getFirstName()).isEqualTo("Jan");
        assertThat(result.getCity()).isEqualTo("Warsaw");
    }

    @Test
    void registerClientWhenDuplicatePeselThrowsIllegalArgument() {
        when(clientRepository.existsByPesel("44051401458")).thenReturn(true);

        assertThatThrownBy(() -> clientService.registerClient(clientPayload()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("pesel");
    }

    @Test
    void registerClientWhenDuplicateEmailThrowsIllegalArgument() {
        when(clientRepository.existsByPesel(any())).thenReturn(false);
        when(clientRepository.existsByEmail("jan@example.com")).thenReturn(true);

        assertThatThrownBy(() -> clientService.registerClient(clientPayload()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("email");
    }

    @Test
    void registerClientSuccess() {
        when(clientRepository.existsByPesel(any())).thenReturn(false);
        when(clientRepository.existsByEmail(any())).thenReturn(false);
        when(clientRepository.save(any())).thenReturn(client());

        ClientDto result = clientService.registerClient(clientPayload());

        assertThat(result.getFirstName()).isEqualTo("Jan");
    }

    @Test
    void getRentalHistoryWhenClientNotFoundThrowsResourceNotFoundException() {
        when(clientRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clientService.getRentalHistory(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getRentalHistoryEmptyRentals() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client()));

        List<?> result = clientService.getRentalHistory(1L);

        assertThat(result).isEmpty();
    }

    private Client client() {
        return Client.builder()
                .firstName("Jan").lastName("Kowalski").pesel("44051401458")
                .birthDate(LocalDate.of(1990, 1, 1))
                .address(Address.builder().city("Warsaw").street("Main St")
                        .zipCode("00-001").buildingNumber("1").build())
                .email("jan@example.com").phoneNumber("+48123456789")
                .drivingLicenceExpiryDate(LocalDate.now().plusYears(5))
                .rentals(new ArrayList<>()).build();
    }

    private ClientPayload clientPayload() {
        return ClientPayload.builder()
                .firstName("Jan").lastName("Kowalski").pesel("44051401458")
                .birthDate(LocalDate.of(1990, 1, 1))
                .email("jan@example.com").phoneNumber("+48123456789")
                .city("Warsaw").street("Main St").zipCode("00-001").buildingNumber("1")
                .drivingLicenceExpiryDate(LocalDate.now().plusYears(5)).build();
    }
}
