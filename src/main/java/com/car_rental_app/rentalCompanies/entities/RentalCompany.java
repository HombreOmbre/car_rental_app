package com.car_rental_app.rentalCompanies.entities;

import com.car_rental_app.adresses.Address;
import com.car_rental_app.rentalBranches.entities.RentalBranch;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.validator.constraints.pl.NIP;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "rentalCompany")
public class RentalCompany {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @NotBlank
    @Size(max = 50)
    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @NotBlank
    @NIP
    @Column(name = "NIP", nullable = false)
    private String NIP;

    @NotNull(message = "Address cannot be null.")
    @OneToOne(fetch = FetchType.EAGER,
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    @JoinColumn(name = "address_id", nullable = false)
    private Address address;

    @NotBlank
    @Email
    @Column(name = "email", nullable = false)
    private String email;

    @NotNull
    @Size(min = 1, message = "At least oen phone number is required")
    @ElementCollection
    @Builder.Default
    @CollectionTable(
            name = "phoneNumbers",
            joinColumns = @JoinColumn(name = "companyId")
    )
    @Column(name = "phoneNumber", nullable = false)
    private List<String> phoneNumbers = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "rentalCompany", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RentalBranch> rentalBranches = new ArrayList<>();

    public void addNewRentalBranch(RentalBranch rentalBranch) {
        rentalBranch.setRentalCompany(this);
        rentalBranches.add(rentalBranch);
    }

    public void removeRentalBranch(RentalBranch rentalBranch) {
        rentalBranch.setRentalCompany(null);
        rentalBranches.remove(rentalBranch);
    }
}
