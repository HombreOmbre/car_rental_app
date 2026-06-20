package com.car_rental_app.rentalBranches.controller;

import com.car_rental_app.cars.dtos.CarDto;
import com.car_rental_app.cars.payloads.CarPayload;
import com.car_rental_app.rentalBranches.service.IRentalBranchService;
import com.car_rental_app.users.workers.payloads.WorkerPayload;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/v1/branches/")
public class RentalBranchController {
    private final IRentalBranchService rentalBranchService;

    public RentalBranchController(IRentalBranchService rentalBranchService) {
        this.rentalBranchService = rentalBranchService;
    }

    @GetMapping("/{branchId}/cars")
    public ResponseEntity<List<CarDto>> getAvailableCars(
            @PathVariable Long branchId
    ) {
        return ResponseEntity.ok().body(rentalBranchService.getAvailableCars(branchId));
    }

    @PostMapping("/{branchId}/cars")
    public ResponseEntity<Void> addCar(
            @PathVariable Long branchId,
            @RequestBody @Valid CarPayload carPayload
    ) {
        rentalBranchService.addCar(branchId, carPayload);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/{branchId}/cars/{registrationNumber}/")
    public ResponseEntity<Void> removeCar(
            @PathVariable Long branchId,
            @PathVariable @NotBlank @Pattern(regexp = "^[A-Z]{2,3}[0-9]{4,5}$|^[A-Z]{2,3}[0-9]{4}[A-Z]$")
            String registrationNumber
    ) {
        rentalBranchService.removeCar(branchId, registrationNumber);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{branchId}/workers/")
    public ResponseEntity<Void> addWorker(
            @PathVariable Long branchId,
            @RequestBody @Valid WorkerPayload workerPayload
    ) {
        rentalBranchService.addWorker(branchId, workerPayload);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/{branchId}/workers/{workerId}/")
    public ResponseEntity<Void> removeWorker(
            @PathVariable Long branchId,
            @PathVariable Long workerId
    ) {
        rentalBranchService.removeWorker(branchId, workerId);

        return ResponseEntity.noContent().build();
    }
}
