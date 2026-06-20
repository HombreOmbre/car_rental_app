package com.car_rental_app.rentals.dtos;

import com.car_rental_app.cars.dtos.CarDto;
import com.car_rental_app.rentalBranches.dtos.RentalBranchDto;
import com.car_rental_app.rentals.entities.RentalStatus;
import com.car_rental_app.users.clients.dtos.ClientDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RentalDto {
    private Long id;
    private LocalDate dateFrom;
    private LocalDate dateTo;
    private RentalStatus status;
    private ClientDto client;
    private CarDto car;
    private RentalBranchDto pickupBranch;
    private RentalBranchDto returnBranch;
    private BigDecimal totalPrice;
}
