package com.car_rental_app.rentals.entities;

import com.car_rental_app.cars.entities.Car;
import com.car_rental_app.rentalBranches.entities.RentalBranch;
import com.car_rental_app.users.clients.entities.Client;
import com.car_rental_app.rentals.additionalFees.entities.AdditionalFee;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "rental")
public class Rental {

    public static final int MIN_DAYS_OF_RENTAL = 3;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @NotNull
    @Column(name = "dateFrom", nullable = false)
    private LocalDate dateFrom;

    @NotNull
    @Column(name = "dateTo", nullable = false)
    private LocalDate dateTo;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private RentalStatus status;

    @ManyToOne
    @JoinColumn(name = "clientId", nullable = false)
    private Client client;

    @ManyToOne
    @JoinColumn(name = "carId", nullable = false)
    private Car car;

    @ManyToOne
    @JoinColumn(name = "pickupBranchId", nullable = false)
    private RentalBranch pickupBranch;

    @ManyToOne
    @JoinColumn(name = "returnBranchId", nullable = false)
    private RentalBranch returnBranch;

    @OneToMany(mappedBy = "rental", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<AdditionalFee> additionalFees = new ArrayList<>();

    public int getRentalDuration() {
        return (int) ChronoUnit.DAYS.between(dateFrom, dateTo);
    }

    public BigDecimal calculateTotalPriceOfAdditionalFees() {
        return additionalFees.stream()
                .map(AdditionalFee::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal calculateTotalPrice() {
        return car.calculateRentalPrice(getRentalDuration())
                .add(calculateTotalPriceOfAdditionalFees());
    }

    public void addNewAdditionalFee(AdditionalFee fee) {
        fee.setRental(this);
        additionalFees.add(fee);
    }

    public void removeAdditionalFee(AdditionalFee fee) {
        if (!additionalFees.contains(fee)) {
            throw new IllegalArgumentException("There is no such additional fee for this rental.");
        }

        fee.setRental(null);
        additionalFees.remove(fee);
    }

    public void changeRentalStatus(RentalStatus newStatus) {
        this.status = newStatus;
    }
}
