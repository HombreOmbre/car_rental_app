package com.car_rental_app.rentalBranches;

import com.car_rental_app.cars.entities.CarStatus;
import com.car_rental_app.cars.entities.GearboxType;
import com.car_rental_app.cars.payloads.CarPayload;
import com.car_rental_app.cars.payloads.CarType;
import com.car_rental_app.exceptions.GlobalExceptionHandler;
import com.car_rental_app.exceptions.ResourceNotFoundException;
import com.car_rental_app.rentalBranches.controller.RentalBranchController;
import com.car_rental_app.rentalBranches.service.IRentalBranchService;
import com.car_rental_app.users.workers.entities.EmploymentType;
import com.car_rental_app.users.workers.payloads.WorkerPayload;
import com.car_rental_app.users.workers.payloads.WorkerType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RentalBranchControllerTest {

    private IRentalBranchService rentalBranchService;
    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        rentalBranchService = mock(IRentalBranchService.class);
        mockMvc = MockMvcBuilders
                .standaloneSetup(new RentalBranchController(rentalBranchService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getAvailableCars() throws Exception {
        when(rentalBranchService.getAvailableCars(1L)).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/branches/1/cars"))
                .andExpect(status().isOk());
    }

    @Test
    void getAvailableCarsWhenBranchNotFound() throws Exception {
        when(rentalBranchService.getAvailableCars(1L))
                .thenThrow(new ResourceNotFoundException("Branch not found: 1"));

        mockMvc.perform(get("/api/v1/branches/1/cars"))
                .andExpect(status().isNotFound());
    }

    @Test
    void addCarValidPayload() throws Exception {
        doNothing().when(rentalBranchService).addCar(eq(1L), any());

        mockMvc.perform(post("/api/v1/branches/1/cars")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(carPayload())))
                .andExpect(status().isCreated());
    }

    @Test
    void addCarWhenBranchNotFound() throws Exception {
        doThrow(new ResourceNotFoundException("Branch not found: 1"))
                .when(rentalBranchService).addCar(eq(1L), any());

        mockMvc.perform(post("/api/v1/branches/1/cars")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(carPayload())))
                .andExpect(status().isNotFound());
    }

    @Test
    void addCarWhenDuplicateRegistration() throws Exception {
        doThrow(new IllegalArgumentException("Car already exists"))
                .when(rentalBranchService).addCar(eq(1L), any());

        mockMvc.perform(post("/api/v1/branches/1/cars")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(carPayload())))
                .andExpect(status().isBadRequest());
    }

    @Test
    void removeCar() throws Exception {
        doNothing().when(rentalBranchService).removeCar(eq(1L), eq("WA1234A"));

        mockMvc.perform(delete("/api/v1/branches/1/cars/WA1234A/"))
                .andExpect(status().isNoContent());
    }

    @Test
    void removeCarWhenCarNotFound() throws Exception {
        doThrow(new ResourceNotFoundException("Car not found"))
                .when(rentalBranchService).removeCar(eq(1L), eq("WA1234A"));

        mockMvc.perform(delete("/api/v1/branches/1/cars/WA1234A/"))
                .andExpect(status().isNotFound());
    }

    @Test
    void addWorkerValidPayload() throws Exception {
        doNothing().when(rentalBranchService).addWorker(eq(1L), any());

        mockMvc.perform(post("/api/v1/branches/1/workers/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(workerPayload())))
                .andExpect(status().isCreated());
    }

    @Test
    void addWorkerWhenBranchNotFound() throws Exception {
        doThrow(new ResourceNotFoundException("Branch not found: 1"))
                .when(rentalBranchService).addWorker(eq(1L), any());

        mockMvc.perform(post("/api/v1/branches/1/workers/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(workerPayload())))
                .andExpect(status().isNotFound());
    }

    @Test
    void removeWorker() throws Exception {
        doNothing().when(rentalBranchService).removeWorker(1L, 10L);

        mockMvc.perform(delete("/api/v1/branches/1/workers/10/"))
                .andExpect(status().isNoContent());
    }

    @Test
    void removeWorkerWhenWorkerNotFound() throws Exception {
        doThrow(new ResourceNotFoundException("Worker not found"))
                .when(rentalBranchService).removeWorker(1L, 10L);

        mockMvc.perform(delete("/api/v1/branches/1/workers/10/"))
                .andExpect(status().isNotFound());
    }

    private CarPayload carPayload() {
        CarPayload p = new CarPayload();
        p.setCarType(CarType.SEDAN);
        p.setRegistrationNumber("WA1234A");
        p.setBrand("BMW");
        p.setModel("X5");
        p.setDateOfPurchase(LocalDate.of(2022, 1, 1));
        p.setStatus(CarStatus.AVAILABLE);
        p.setIsElectric(false);
        p.setGearbox(GearboxType.AUTOMATIC);
        p.setPrice(new BigDecimal("200.00"));
        p.setExecutiveLevel(3);
        return p;
    }

    private WorkerPayload workerPayload() {
        WorkerPayload p = new WorkerPayload();
        p.setWorkerType(WorkerType.EMPLOYEE);
        p.setFirstName("Jan");
        p.setLastName("Kowalski");
        p.setPesel("44051401458");
        p.setBirthDate(LocalDate.of(1990, 1, 1));
        p.setCity("Warsaw");
        p.setStreet("Main St");
        p.setZipCode("00-001");
        p.setBuildingNumber("1");
        p.setEmail("jan@example.com");
        p.setPhoneNumber("+48123456789");
        p.setHireDate(LocalDate.of(2022, 1, 1));
        p.setEmploymentType(EmploymentType.FULL_TIME);
        p.setSalary(new BigDecimal("5000.00"));
        p.setPerformanceRating(3);
        return p;
    }
}
