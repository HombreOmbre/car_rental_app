package com.car_rental_app.rentals;

import com.car_rental_app.exceptions.GlobalExceptionHandler;
import com.car_rental_app.exceptions.ResourceNotFoundException;
import com.car_rental_app.rentals.additionalFees.entities.FeeType;
import com.car_rental_app.rentals.additionalFees.payloads.AdditionalFeePayload;
import com.car_rental_app.rentals.controller.RentalController;
import com.car_rental_app.rentals.dtos.RentalDto;
import com.car_rental_app.rentals.dtos.TotalPriceWithAdditionalFeesDto;
import com.car_rental_app.rentals.payloads.RentalPayload;
import com.car_rental_app.rentals.services.IRentalService;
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

class RentalControllerTest {

    private IRentalService rentalService;
    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        rentalService = mock(IRentalService.class);
        mockMvc = MockMvcBuilders
                .standaloneSetup(new RentalController(rentalService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void makeReservationValidPayload() throws Exception {
        when(rentalService.makeRentalReservation(any()))
                .thenReturn(RentalDto.builder().id(1L).build());

        mockMvc.perform(post("/api/v1/rentals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(rentalPayload())))
                .andExpect(status().isCreated());
    }

    @Test
    void makeReservationNullDates() throws Exception {
        RentalPayload invalid = new RentalPayload(null, null, 1L, 1L, 1L, 2L);

        mockMvc.perform(post("/api/v1/rentals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void makeReservationWhenIllegalArgument() throws Exception {
        doThrow(new IllegalArgumentException("Date from must be before date to"))
                .when(rentalService).makeRentalReservation(any());

        mockMvc.perform(post("/api/v1/rentals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(rentalPayload())))
                .andExpect(status().isBadRequest());
    }

    @Test
    void makeReservationWhenNotFound() throws Exception {
        doThrow(new ResourceNotFoundException("Client not found: 1"))
                .when(rentalService).makeRentalReservation(any());

        mockMvc.perform(post("/api/v1/rentals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(rentalPayload())))
                .andExpect(status().isNotFound());
    }

    @Test
    void getTotalPrice() throws Exception {
        when(rentalService.getTotalPrice(1L))
                .thenReturn(TotalPriceWithAdditionalFeesDto.builder()
                        .totalPrice(new BigDecimal("500.00"))
                        .additionalFees(List.of())
                        .build());

        mockMvc.perform(get("/api/v1/rentals/1/totalPrice"))
                .andExpect(status().isOk());
    }

    @Test
    void getTotalPriceWhenNotFound() throws Exception {
        when(rentalService.getTotalPrice(1L))
                .thenThrow(new ResourceNotFoundException("Rental not found: 1"));

        mockMvc.perform(get("/api/v1/rentals/1/totalPrice"))
                .andExpect(status().isNotFound());
    }

    @Test
    void addAdditionalFeeValidPayload() throws Exception {
        when(rentalService.addAdditionalFeeToRental(eq(1L), any())).thenReturn(null);

        mockMvc.perform(post("/api/v1/rentals/1/fees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(feePayload())))
                .andExpect(status().isCreated());
    }

    @Test
    void addAdditionalFeeInvalidPayload() throws Exception {
        AdditionalFeePayload invalid = new AdditionalFeePayload();
        invalid.setFeeType(null);

        mockMvc.perform(post("/api/v1/rentals/1/fees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addAdditionalFeeWhenRentalNotFound() throws Exception {
        doThrow(new ResourceNotFoundException("Rental not found: 1"))
                .when(rentalService).addAdditionalFeeToRental(eq(1L), any());

        mockMvc.perform(post("/api/v1/rentals/1/fees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(feePayload())))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteAdditionalFee() throws Exception {
        doNothing().when(rentalService).deleteAdditionalFee(1L, 5L);

        mockMvc.perform(delete("/api/v1/rentals/1/fees/5"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteAdditionalFeeWhenNotFound() throws Exception {
        doThrow(new ResourceNotFoundException("Fee not found: 5"))
                .when(rentalService).deleteAdditionalFee(1L, 5L);

        mockMvc.perform(delete("/api/v1/rentals/1/fees/5"))
                .andExpect(status().isNotFound());
    }

    private RentalPayload rentalPayload() {
        return new RentalPayload(
                LocalDate.now().plusDays(5),
                LocalDate.now().plusDays(10),
                1L, 1L, 1L, 2L
        );
    }

    private AdditionalFeePayload feePayload() {
        AdditionalFeePayload p = new AdditionalFeePayload();
        p.setFeeType(FeeType.DAMAGE);
        p.setAmount(new BigDecimal("50.00"));
        p.setDescription("Small scratch on door");
        return p;
    }
}
