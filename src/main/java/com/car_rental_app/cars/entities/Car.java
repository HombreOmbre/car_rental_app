package com.car_rental_app.cars.entities;

import com.car_rental_app.rentalBranches.entities.RentalBranch;
import com.car_rental_app.rentals.entities.Rental;
import com.car_rental_app.rentals.entities.RentalStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@Entity
@SuperBuilder
@Table(name = "car")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Car {

    protected Car() {}

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    protected Long id;

    @NotBlank(message = "Registration number cannot be null or blank.")
    @Pattern(regexp = "^[A-Z]{2,3}[0-9]{4,5}$|^[A-Z]{2,3}[0-9]{4}[A-Z]$")
    @Column(name = "registrationNumber", nullable = false)
    protected String registrationNumber;

    @NotBlank(message = "Brand name cannot be null or blank.")
    @Column(name = "brand", nullable = false)
    protected String brand;

    @NotBlank(message = "Model of the car cannot be null or blank.")
    @Column(name = "model", nullable = false)
    protected String model;

    @NotNull(message = "Date of purchase cannot be null.")
    @Column(name = "dateOfPurchase", nullable = false)
    protected LocalDate dateOfPurchase;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    protected CarStatus status;

    @NotNull
    @Column(name = "isElectric", nullable = false)
    protected Boolean isElectric;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "gearbox", nullable = false)
    protected GearboxType gearbox;

    @NotNull
    @Column(name = "price", nullable = false)
    protected BigDecimal price;

    @Builder.Default
    @OneToMany(mappedBy = "car", fetch = FetchType.LAZY)
    protected List<Rental> rentals = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "rentalBranchId")
    protected RentalBranch rentalBranch;

    public abstract BigDecimal calculateRentalPrice(int days);

    public boolean isAvailable() {
        return status == CarStatus.AVAILABLE;
    }

    public boolean isCarAvailableInPeriod(LocalDate from, LocalDate to) {
        return rentals.stream()
                .filter(rental -> rental.getStatus() == RentalStatus.RESERVED ||
                        rental.getStatus() == RentalStatus.ACTIVE)
                .noneMatch(rental -> from.isBefore(rental.getDateTo()) && to.isAfter(rental.getDateFrom()));
    }

    public void addRental(Rental rental) {
        if (rental == null) {
            throw new IllegalArgumentException("Rental cannot be null.");
        }

        rental.setCar(this);
        rentals.add(rental);
    }

    public void changeCarStatus(CarStatus carStatus) {
        if (carStatus == null) {
            throw new IllegalArgumentException("Car status cannot be null");
        }

        this.status = carStatus;
    }
}
