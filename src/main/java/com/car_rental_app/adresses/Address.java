package com.car_rental_app.adresses;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "address")
public class Address {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @NotBlank(message = "City name cannot be null or blank")
    @Size(max = 50, message = "City name is too long. Max length is 50.")
    @Column(name = "city", nullable = false, length = 50)
    private String city;

    @NotBlank(message = "Street name cannot be null or blank")
    @Size(max = 50, message = "Street name is too long. Max length is 50.")
    @Column(name = "street", nullable = false, length = 50)
    private String street;

    @NotBlank(message = "Zip code name cannot be null or blank")
    @Size(max = 6, message = "Zip code is too long")
    @Pattern(regexp = "^\\d{2}-\\d{3}$", message = "Wrong zip code pattern, try: \"00-100\"")
    @Column(name = "zipCode", nullable = false, length = 6)
    private String zipCode;

    @NotBlank(message = "Building number cannot be null or blank")
    @Size(max = 6, message = "Building number is too long")
    @Pattern(regexp = "^\\d+\\D?$", message = "Wrong building number pattern")
    @Column(name = "buildingNumber", nullable = false, length = 6)
    private String buildingNumber;

    @Size(max = 6, message = "Flat number is too long")
    @Pattern(regexp = "^\\d+$", message = "Wrong building number pattern")
    @Column(name = "flatNumber", nullable = true, length = 6)
    private String flatNumber;
}
