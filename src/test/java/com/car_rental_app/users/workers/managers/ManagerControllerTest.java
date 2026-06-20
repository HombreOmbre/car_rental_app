package com.car_rental_app.users.workers.managers;

import com.car_rental_app.exceptions.GlobalExceptionHandler;
import com.car_rental_app.exceptions.ResourceNotFoundException;
import com.car_rental_app.users.workers.managers.controllers.ManagerController;
import com.car_rental_app.users.workers.managers.dtos.ReportDto;
import com.car_rental_app.users.workers.managers.services.IManagerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ManagerControllerTest {

    private IManagerService managerService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        managerService = mock(IManagerService.class);
        mockMvc = MockMvcBuilders
                .standaloneSetup(new ManagerController(managerService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void generateReport() throws Exception {
        when(managerService.generateReport(1L)).thenReturn(ReportDto.builder().build());

        mockMvc.perform(get("/api/v1/managers/1"))
                .andExpect(status().isOk());
    }

    @Test
    void generateReportWhenNotFound() throws Exception {
        when(managerService.generateReport(1L))
                .thenThrow(new ResourceNotFoundException("Manager not found: 1"));

        mockMvc.perform(get("/api/v1/managers/1"))
                .andExpect(status().isNotFound());
    }
}
