package com.car_rental_app.users.entities;

import com.car_rental_app.adresses.Address;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.validator.constraints.pl.PESEL;

import java.time.LocalDate;
import java.time.Period;

@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
public abstract class User {

    protected User() {}

    @Id
    @GeneratedValue(strategy = GenerationType.TABLE)
    private Long id;

    @NotBlank(message = "First name cannot be null or blank.")
    @Size(max = 50, message = "Too long first name.")
    @Column(name = "firstName", nullable = false, length = 50)
    private String firstName;

    @Column(name = "secondName", nullable = true, length = 50)
    private String secondName;

    @NotBlank(message = "Last name cannot be null or empty.")
    @Size(max = 50, message = "Too long last name.")
    @Column(name = "lastName", nullable = false, length = 50)
    private String lastName;

    @PESEL
    @Column(name = "pesel", nullable = false, length = 11)
    private String pesel;

    @NotNull(message = "Birth date cannot be null.")
    @Past(message = "Birth date must be in the past.")
    @Column(name = "birthDate", nullable = false)
    private LocalDate birthDate;

    @NotNull(message = "Address cannot be null.")
    @OneToOne(fetch = FetchType.EAGER,
        cascade = CascadeType.ALL,
        orphanRemoval = true)
    @JoinColumn(name = "address", nullable = false)
    private Address address;

    @NotNull(message = "Email cannot be null.")
    @Email(message = "Wrong email address.")
    @Column(name = "email", nullable = false, length = 100)
    private String email;

    @NotNull(message = "Phone number cannot be null.")
    @Pattern(regexp = "^\\+48\\d{9}$", message = "Wrong pattern. Try: +48123456789")
    @Column(name = "phoneNumber", nullable = false, length = 12)
    private String phoneNumber;

    public int getAge() {
        return Period.between(birthDate, LocalDate.now()).getYears();
    }
}
