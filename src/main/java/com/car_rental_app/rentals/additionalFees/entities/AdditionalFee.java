package com.car_rental_app.rentals.additionalFees.entities;

import com.car_rental_app.rentals.entities.Rental;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Builder
@AllArgsConstructor
@Table(name = "additionalFee")
public class AdditionalFee {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "feeType", nullable = false)
    private FeeType feeType;

    @NotNull
    @Column(name = "amount", nullable = false)
    private BigDecimal amount;

    @NotBlank
    @Size(min = 5, max = 500)
    @Column(name = "description", nullable = false, length = 500)
    private String description;

    @ManyToOne
    @JoinColumn(name = "rentalId", nullable = false)
    private Rental rental;
}
