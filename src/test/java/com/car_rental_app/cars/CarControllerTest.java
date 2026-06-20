package com.car_rental_app.cars;

import com.car_rental_app.cars.controller.CarController;
import com.car_rental_app.cars.entities.CarStatus;
import com.car_rental_app.cars.payloads.CarStatusPayload;
import com.car_rental_app.cars.service.ICarService;
import com.car_rental_app.exceptions.GlobalExceptionHandler;
import com.car_rental_app.exceptions.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.ObjectMapper;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CarControllerTest {

    private ICarService carService;
    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        carService = mock(ICarService.class);
        mockMvc = MockMvcBuilders
                .standaloneSetup(new CarController(carService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void changeCarStatusValidRequest() throws Exception {
        mockMvc.perform(put("/api/v1/cars/1/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CarStatusPayload("WA1234A", CarStatus.SERVICE))))
                .andExpect(status().isOk());

        verify(carService).changeCarStatus(eq(1L), any());
    }

    @Test
    void changeCarStatusNullStatus() throws Exception {
        mockMvc.perform(put("/api/v1/cars/1/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CarStatusPayload("WA1234A", null))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void changeCarStatusBlankRegistration() throws Exception {
        mockMvc.perform(put("/api/v1/cars/1/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CarStatusPayload("", CarStatus.SERVICE))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void changeCarStatusCarNotFound() throws Exception {
        doThrow(new ResourceNotFoundException("Car not found: 1"))
                .when(carService).changeCarStatus(eq(1L), any());

        mockMvc.perform(put("/api/v1/cars/1/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CarStatusPayload("WA1234A", CarStatus.SERVICE))))
                .andExpect(status().isNotFound());
    }

    @Test
    void changeCarStatusRegistrationMismatch() throws Exception {
        doThrow(new IllegalArgumentException("Different registration number"))
                .when(carService).changeCarStatus(eq(1L), any());

        mockMvc.perform(put("/api/v1/cars/1/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CarStatusPayload("WA1234A", CarStatus.SERVICE))))
                .andExpect(status().isBadRequest());
    }
}
