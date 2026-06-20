package com.car_rental_app.users.workers;

import com.car_rental_app.exceptions.GlobalExceptionHandler;
import com.car_rental_app.exceptions.ResourceNotFoundException;
import com.car_rental_app.users.workers.controllers.WorkerController;
import com.car_rental_app.users.workers.dtos.EmployeeDto;
import com.car_rental_app.users.workers.dtos.ManagerDto;
import com.car_rental_app.users.workers.payloads.DemotePayload;
import com.car_rental_app.users.workers.payloads.PromotePayload;
import com.car_rental_app.users.workers.services.IWorkerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.ObjectMapper;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class WorkerControllerTest {

    private IWorkerService workerService;
    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        workerService = mock(IWorkerService.class);
        mockMvc = MockMvcBuilders
                .standaloneSetup(new WorkerController(workerService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void promoteEmployee() throws Exception {
        when(workerService.promoteEmployee(any())).thenReturn(ManagerDto.builder().build());

        mockMvc.perform(put("/api/v1/workers/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(promotePayload())))
                .andExpect(status().isOk());
    }

    @Test
    void promoteEmployeeWhenNotFound() throws Exception {
        when(workerService.promoteEmployee(any()))
                .thenThrow(new ResourceNotFoundException("Employee not found"));

        mockMvc.perform(put("/api/v1/workers/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(promotePayload())))
                .andExpect(status().isNotFound());
    }

    @Test
    void demoteManager() throws Exception {
        when(workerService.demoteManager(any())).thenReturn(EmployeeDto.builder().build());

        mockMvc.perform(put("/api/v1/workers/managers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(demotePayload())))
                .andExpect(status().isOk());
    }

    @Test
    void demoteManagerWhenNotFound() throws Exception {
        when(workerService.demoteManager(any()))
                .thenThrow(new ResourceNotFoundException("Manager not found"));

        mockMvc.perform(put("/api/v1/workers/managers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(demotePayload())))
                .andExpect(status().isNotFound());
    }

    private PromotePayload promotePayload() {
        PromotePayload p = new PromotePayload();
        p.setEmployeeId(1L); p.setPesel("44051401458"); p.setRentalBranchId(1L);
        return p;
    }

    private DemotePayload demotePayload() {
        DemotePayload p = new DemotePayload();
        p.setManagerId(1L); p.setPesel("44051401458"); p.setRentalBranchId(1L); p.setPerformanceRating(3);
        return p;
    }
}
