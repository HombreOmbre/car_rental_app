package com.car_rental_app.rentalBranches.entities;

import com.car_rental_app.adresses.Address;
import com.car_rental_app.cars.entities.Car;
import com.car_rental_app.rentalCompanies.entities.RentalCompany;
import com.car_rental_app.rentals.entities.Rental;
import com.car_rental_app.users.workers.entities.Worker;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.*;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "rentalBranch")
public class RentalBranch {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @NotBlank
    @Pattern(regexp = "^[A-Z]{3}-\\d{3}$")
    @Column(name = "branchCode", nullable = false, length = 7)
    private String branchCode;

    @NotNull
    @Column(name = "openFrom", nullable = false)
    private LocalTime openFrom;

    @NotNull
    @Column(name = "openTo", nullable = false)
    private LocalTime openTo;

    @NotNull
    @OneToOne(fetch = FetchType.EAGER,
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    @JoinColumn(name = "address", nullable = false)
    private Address address;

    @Builder.Default
    @OneToMany(mappedBy = "rentalBranch", fetch = FetchType.LAZY)
    private List<Car> cars = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "rentalBranch", fetch = FetchType.LAZY)
    private List<Worker> workers = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "companyId", nullable = false)
    private RentalCompany rentalCompany;

    @Builder.Default
    @OneToMany(mappedBy = "pickupBranch", fetch = FetchType.LAZY)
    private List<Rental> rentalPickups = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "returnBranch", fetch = FetchType.LAZY)
    private List<Rental> rentalReturns = new ArrayList<>();

    public void addCar(Car car) {
        car.setRentalBranch(this);
        cars.add(car);
    }

    public void removeCar(Car car) {
        car.setRentalBranch(null);
        cars.remove(car);
    }

    public void addWorker(Worker worker) {
        worker.setRentalBranch(this);
        workers.add(worker);
    }

    public void removeWorker(Worker worker) {
        worker.setRentalBranch(null);
        workers.remove(worker);
    }
}
