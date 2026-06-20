package com.car_rental_app.users.clients.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClientDto {
    private Long id;
    private String firstName;
    private String secondName;
    private String lastName;
    private LocalDate birthDate;
    private String email;
    private String phoneNumber;
    private String city;
    private String street;
    private String zipCode;
    private String buildingNumber;
    private String flatNumber;
}
