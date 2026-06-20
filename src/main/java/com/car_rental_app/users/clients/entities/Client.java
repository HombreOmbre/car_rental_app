package com.car_rental_app.users.clients.entities;

import com.car_rental_app.cars.entities.Car;
import com.car_rental_app.rentalBranches.entities.RentalBranch;
import com.car_rental_app.rentals.entities.Rental;
import com.car_rental_app.rentals.entities.RentalStatus;
import com.car_rental_app.users.entities.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(name = "client")
public class Client
    extends User {

    protected Client() {}

    @NotNull
    @Column(name = "drivingLicenceExpiryDate", nullable = false)
    private LocalDate drivingLicenceExpiryDate;

    @OneToMany(mappedBy = "client", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Rental> rentals = new ArrayList<>();

    public BigDecimal calculateLoyaltyBonus() {
        long completedRentals = rentals.stream()
                .filter(rental -> rental.getStatus() == RentalStatus.COMPLETED)
                .count();

        long discountSteps = Math.min(completedRentals / 5, 4);
        return BigDecimal.valueOf(discountSteps * 5);
    }

    public boolean hasOverlappingRental(LocalDate from, LocalDate to) {
        return rentals.stream()
                .filter(rental -> rental.getStatus() == RentalStatus.RESERVED ||
                        rental.getStatus() == RentalStatus.ACTIVE)
                .anyMatch(rental -> from.isBefore(rental.getDateTo()) && to.isAfter(rental.getDateFrom()));
    }

    public Rental makeReservation(
            LocalDate from,
            LocalDate to,
            Car car,
            RentalBranch pickupBranch,
            RentalBranch returnBranch
    ) {
        if (drivingLicenceExpiryDate.isBefore(to)) {
            throw new IllegalArgumentException("Client driving licence expiring before rental end.");
        }

        if (hasOverlappingRental(from, to)) {
            throw new IllegalArgumentException("Client has overlapping rentals.");
        }

        Rental rental =  Rental.builder()
                .dateFrom(from)
                .dateTo(to)
                .status(RentalStatus.RESERVED)
                .pickupBranch(pickupBranch)
                .returnBranch(returnBranch)
                .build();

        addRental(rental);
        car.addRental(rental);

        return rental;
    }

    public void addRental(Rental rental) {
        if (rental == null) {
            throw new IllegalArgumentException("Rental cannot be null.");
        }

        rental.setClient(this);
        rentals.add(rental);
    }
}
