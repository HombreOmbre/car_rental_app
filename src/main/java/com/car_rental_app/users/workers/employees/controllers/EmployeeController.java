package com.car_rental_app.users.workers.employees.controllers;

import com.car_rental_app.rentals.dtos.RentalDto;
import com.car_rental_app.users.workers.employees.payloads.PickupRentalPayload;
import com.car_rental_app.users.workers.employees.payloads.ReturnRentalPayload;
import com.car_rental_app.users.workers.employees.services.IEmployeeService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/employee")
public class EmployeeController {

    private final IEmployeeService employeeService;

    public EmployeeController(IEmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @PutMapping("/{employeeId}/rentals/")
    public ResponseEntity<RentalDto> processRentalPickup(
            @PathVariable Long employeeId,
            @RequestBody @Valid PickupRentalPayload processRentalPayload
    ) {

        RentalDto rentalDto = employeeService.processPickup(employeeId, processRentalPayload);

        return ResponseEntity.ok().body(rentalDto);
    }

    @PutMapping("/{employeeId}/rentals")
    public ResponseEntity<RentalDto> processRentalReturn(
            @PathVariable Long employeeId,
            @RequestBody @Valid ReturnRentalPayload returnRentalPayload
    ) {
        RentalDto rentalDto = employeeService.processReturn(employeeId, returnRentalPayload);

        return ResponseEntity.ok().body(rentalDto);
    }
}
