package com.car_rental_app.rentals.controller;

import com.car_rental_app.rentals.additionalFees.dtos.AdditionalFeeDto;
import com.car_rental_app.rentals.dtos.RentalDto;
import com.car_rental_app.rentals.dtos.TotalPriceWithAdditionalFeesDto;
import com.car_rental_app.rentals.additionalFees.payloads.AdditionalFeePayload;
import com.car_rental_app.rentals.payloads.RentalPayload;
import com.car_rental_app.rentals.services.IRentalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/rentals")
public class RentalController {

    private final IRentalService rentalService;

    public RentalController(IRentalService rentalService) {
        this.rentalService = rentalService;
    }

    @PostMapping
    public ResponseEntity<RentalDto> makeReservation(
            @RequestBody @Valid RentalPayload rentalPayload
    ) {
        RentalDto createdRental = rentalService.makeRentalReservation(rentalPayload);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdRental.getId())
                .toUri();

        return ResponseEntity.created(location).body(createdRental);
    }

    @GetMapping("/{rentalId}/totalPrice")
    public ResponseEntity<TotalPriceWithAdditionalFeesDto> getTotalPrice(
            @PathVariable Long rentalId
    ) {
        return ResponseEntity.ok().body(rentalService.getTotalPrice(rentalId));
    }

    @PostMapping("/{rentalId}/fees")
    public ResponseEntity<AdditionalFeeDto> addAdditionalFeeToRental(
            @PathVariable Long rentalId,
            @RequestBody @Valid AdditionalFeePayload additionalFeePayload
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(rentalService.addAdditionalFeeToRental(rentalId, additionalFeePayload));
    }

    @DeleteMapping("/{rentalId}/fees/{feeId}")
    public ResponseEntity<Void> deleteAdditionalFee(
            @PathVariable Long rentalId,
            @PathVariable Long feeId
    ) {
        rentalService.deleteAdditionalFee(rentalId, feeId);

        return ResponseEntity.noContent().build();
    }
}
