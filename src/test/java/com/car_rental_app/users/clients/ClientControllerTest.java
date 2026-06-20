package com.car_rental_app.users.clients;

import com.car_rental_app.exceptions.GlobalExceptionHandler;
import com.car_rental_app.exceptions.ResourceNotFoundException;
import com.car_rental_app.users.clients.controller.ClientController;
import com.car_rental_app.users.clients.dtos.ClientDto;
import com.car_rental_app.users.clients.payloads.ClientPayload;
import com.car_rental_app.users.clients.service.IClientService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ClientControllerTest {

    private IClientService clientService;
    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        clientService = mock(IClientService.class);
        mockMvc = MockMvcBuilders
                .standaloneSetup(new ClientController(clientService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getClientById() throws Exception {
        when(clientService.getClientById(1L)).thenReturn(ClientDto.builder().build());

        mockMvc.perform(get("/api/v1/clients/1"))
                .andExpect(status().isOk());
    }

    @Test
    void getClientByIdWhenNotFound() throws Exception {
        when(clientService.getClientById(1L))
                .thenThrow(new ResourceNotFoundException("Client not found: 1"));

        mockMvc.perform(get("/api/v1/clients/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getRentalHistory() throws Exception {
        when(clientService.getRentalHistory(1L)).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/clients/1/rentals/"))
                .andExpect(status().isOk());
    }

    @Test
    void addNewClientValidPayload() throws Exception {
        when(clientService.registerClient(any())).thenReturn(ClientDto.builder().build());

        mockMvc.perform(post("/api/v1/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validClientPayload())))
                .andExpect(status().isCreated());
    }

    @Test
    void addNewClientInvalidPayload() throws Exception {
        ClientPayload invalid = ClientPayload.builder()
                .firstName("").lastName("Kowalski").build();

        mockMvc.perform(post("/api/v1/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }

    private ClientPayload validClientPayload() {
        return ClientPayload.builder()
                .firstName("Jan").lastName("Kowalski").pesel("44051401458")
                .birthDate(LocalDate.of(1990, 1, 1))
                .email("jan@example.com").phoneNumber("+48123456789")
                .city("Warsaw").street("Main St").zipCode("00-001").buildingNumber("1")
                .drivingLicenceExpiryDate(LocalDate.now().plusYears(5)).build();
    }
}
