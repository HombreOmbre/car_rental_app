package com.car_rental_app.rentalBranches.payloads;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RentalBranchPostPayload {
    @NotBlank(message = "Branch code cannot be null or blank.")
    @Pattern(regexp = "^[A-Z]{3}-\\d{3}$")
    private String branchCode;

    @NotNull(message = "Open from cannot be null.")
    private LocalTime openFrom;

    @NotNull(message = "Open to cannot be null.")
    private LocalTime openTo;

    @NotBlank(message = "City name cannot be null or blank")
    @Size(max = 50, message = "City name is too long. Max length is 50.")
    private String city;

    @NotBlank(message = "Street name cannot be null or blank")
    @Size(max = 50, message = "Street name is too long. Max length is 50.")
    private String street;

    @NotBlank(message = "Zip code name cannot be null or blank")
    @Size(max = 6, message = "Zip code is too long")
    @Pattern(regexp = "^\\d{2}-\\d{3}$", message = "Wrong zip code pattern, try: \"00-100\"")
    private String zipCode;

    @NotBlank(message = "Building number cannot be null or blank")
    @Size(max = 6, message = "Building number is too long")
    @Pattern(regexp = "^\\d+\\D?$", message = "Wrong building number pattern")
    private String buildingNumber;

    @Size(max = 6, message = "Flat number is too long")
    @Pattern(regexp = "^\\d+$", message = "Wrong building number pattern")
    private String flatNumber;
}
