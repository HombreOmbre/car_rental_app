package com.car_rental_app.users.workers.employees;

import com.car_rental_app.cars.entities.CarStatus;
import com.car_rental_app.exceptions.GlobalExceptionHandler;
import com.car_rental_app.exceptions.ResourceNotFoundException;
import com.car_rental_app.rentals.entities.RentalStatus;
import com.car_rental_app.users.workers.employees.controllers.EmployeeController;
import com.car_rental_app.users.workers.employees.payloads.PickupRentalPayload;
import com.car_rental_app.users.workers.employees.payloads.ReturnRentalPayload;
import com.car_rental_app.users.workers.employees.services.IEmployeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class EmployeeControllerTest {

    private IEmployeeService employeeService;
    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        employeeService = mock(IEmployeeService.class);
        mockMvc = MockMvcBuilders
                .standaloneSetup(new EmployeeController(employeeService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void processPickupValidPayload() throws Exception {
        when(employeeService.processPickup(eq(1L), any())).thenReturn(null);

        mockMvc.perform(put("/api/v1/employee/1/rentals/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(pickupPayload())))
                .andExpect(status().isOk());
    }

    @Test
    void processPickupWhenNotFound() throws Exception {
        when(employeeService.processPickup(eq(1L), any()))
                .thenThrow(new ResourceNotFoundException("Employee not found: 1"));

        mockMvc.perform(put("/api/v1/employee/1/rentals/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(pickupPayload())))
                .andExpect(status().isNotFound());
    }

    @Test
    void processReturnValidPayload() throws Exception {
        when(employeeService.processReturn(eq(1L), any())).thenReturn(null);

        mockMvc.perform(put("/api/v1/employee/1/rentals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(returnPayload())))
                .andExpect(status().isOk());
    }

    @Test
    void processReturnWhenIllegalArgument() throws Exception {
        when(employeeService.processReturn(eq(1L), any()))
                .thenThrow(new IllegalArgumentException("Wrong branch code."));

        mockMvc.perform(put("/api/v1/employee/1/rentals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(returnPayload())))
                .andExpect(status().isBadRequest());
    }

    private PickupRentalPayload pickupPayload() {
        PickupRentalPayload p = new PickupRentalPayload();
        p.setRentalId(5L); p.setBranchCode("WAR-001"); p.setStatus(RentalStatus.ACTIVE);
        return p;
    }

    private ReturnRentalPayload returnPayload() {
        ReturnRentalPayload p = new ReturnRentalPayload();
        p.setRentalId(5L); p.setBranchCode("WAR-001");
        p.setStatus(RentalStatus.COMPLETED); p.setCarStatus(CarStatus.AVAILABLE); p.setFees(List.of());
        return p;
    }
}
