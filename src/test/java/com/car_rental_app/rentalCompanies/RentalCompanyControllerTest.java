package com.car_rental_app.rentalCompanies;

import com.car_rental_app.exceptions.GlobalExceptionHandler;
import com.car_rental_app.exceptions.ResourceNotFoundException;
import com.car_rental_app.rentalBranches.payloads.RentalBranchPostPayload;
import com.car_rental_app.rentalCompanies.controller.RentalCompanyController;
import com.car_rental_app.rentalCompanies.service.IRentalCompanyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RentalCompanyControllerTest {

    private IRentalCompanyService rentalCompanyService;
    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        rentalCompanyService = mock(IRentalCompanyService.class);
        mockMvc = MockMvcBuilders
                .standaloneSetup(new RentalCompanyController(rentalCompanyService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getAllRentalCompanies() throws Exception {
        when(rentalCompanyService.getAllRentalCompanies()).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/companies"))
                .andExpect(status().isOk());
    }

    @Test
    void addBranchValidPayload() throws Exception {
        doNothing().when(rentalCompanyService).addRentalBranch(eq(1L), any());

        mockMvc.perform(post("/api/v1/companies/1/branches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(branchPayload())))
                .andExpect(status().isCreated());
    }

    @Test
    void addBranchWhenCompanyNotFound() throws Exception {
        doThrow(new ResourceNotFoundException("Company not found: 1"))
                .when(rentalCompanyService).addRentalBranch(eq(1L), any());

        mockMvc.perform(post("/api/v1/companies/1/branches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(branchPayload())))
                .andExpect(status().isNotFound());
    }

    @Test
    void addBranchInvalidPayload() throws Exception {
        RentalBranchPostPayload invalid = new RentalBranchPostPayload(
                "", LocalTime.of(8, 0), LocalTime.of(20, 0),
                "Warsaw", "Main St", "00-001", "1", null
        );

        mockMvc.perform(post("/api/v1/companies/1/branches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void removeBranch() throws Exception {
        doNothing().when(rentalCompanyService).removeRentalBranch(1L, 5L);

        mockMvc.perform(delete("/api/v1/companies/1/branches/5"))
                .andExpect(status().isNoContent());
    }

    @Test
    void removeBranchWhenNotFound() throws Exception {
        doThrow(new ResourceNotFoundException("Branch not found: 5"))
                .when(rentalCompanyService).removeRentalBranch(1L, 5L);

        mockMvc.perform(delete("/api/v1/companies/1/branches/5"))
                .andExpect(status().isNotFound());
    }

    private RentalBranchPostPayload branchPayload() {
        return new RentalBranchPostPayload(
                "WAR-001", LocalTime.of(8, 0), LocalTime.of(20, 0),
                "Warsaw", "Main St", "00-001", "1", null
        );
    }
}
