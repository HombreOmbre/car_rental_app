package com.car_rental_app.users.clients;

import com.car_rental_app.adresses.Address;
import com.car_rental_app.cars.entities.*;
import com.car_rental_app.rentalBranches.entities.RentalBranch;
import com.car_rental_app.rentals.entities.Rental;
import com.car_rental_app.rentals.entities.RentalStatus;
import com.car_rental_app.users.clients.entities.Client;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

class ClientTest {

    private static final LocalDate FROM = LocalDate.of(2026, 8, 1);
    private static final LocalDate TO   = LocalDate.of(2026, 8, 10);

    private RentalBranch pickup;
    private RentalBranch returnBranch;
    private Coupe car;

    @BeforeEach
    void setUp() {
        pickup = RentalBranch.builder().branchCode("WAR-001")
                .cars(new ArrayList<>()).workers(new ArrayList<>())
                .rentalPickups(new ArrayList<>()).rentalReturns(new ArrayList<>()).build();
        returnBranch = RentalBranch.builder().branchCode("GDA-001")
                .cars(new ArrayList<>()).workers(new ArrayList<>())
                .rentalPickups(new ArrayList<>()).rentalReturns(new ArrayList<>()).build();
        car = Coupe.builder()
                .brand("BMW").model("4 Series").registrationNumber("WA1234A")
                .dateOfPurchase(LocalDate.of(2022, 1, 1))
                .status(CarStatus.AVAILABLE).isElectric(false)
                .gearbox(GearboxType.AUTOMATIC)
                .price(new BigDecimal("100.00")).isConvertible(false)
                .rentals(new ArrayList<>()).build();
    }

    @Test
    void calculateLoyaltyBonusNoCompletedRentals() {
        assertThat(client(new ArrayList<>()).calculateLoyaltyBonus())
                .isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void calculateLoyaltyBonusLessThan5Completed() {
        List<Rental> rentals = new ArrayList<>(List.of(
                completedRental(), completedRental(), completedRental()));
        assertThat(client(rentals).calculateLoyaltyBonus())
                .isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void calculateLoyaltyBonus5Completed() {
        List<Rental> rentals = new ArrayList<>();
        for (int i = 0; i < 5; i++) rentals.add(completedRental());
        assertThat(client(rentals).calculateLoyaltyBonus())
                .isEqualByComparingTo("5");
    }

    @Test
    void calculateLoyaltyBonusCappedAt4Steps() {
        List<Rental> rentals = new ArrayList<>();
        for (int i = 0; i < 30; i++) rentals.add(completedRental());
        assertThat(client(rentals).calculateLoyaltyBonus())
                .isEqualByComparingTo("20");
    }

    @Test
    void hasOverlappingRentalWhenNoRentals() {
        assertThat(client(new ArrayList<>()).hasOverlappingRental(FROM, TO)).isFalse();
    }

    @Test
    void hasOverlappingRentalWhenOverlapping() {
        Rental active = Rental.builder().status(RentalStatus.ACTIVE)
                .dateFrom(LocalDate.of(2026, 8, 5)).dateTo(LocalDate.of(2026, 8, 15))
                .additionalFees(new ArrayList<>()).build();
        assertThat(client(new ArrayList<>(List.of(active))).hasOverlappingRental(FROM, TO)).isTrue();
    }

    @Test
    void hasOverlappingRentalCompletedRentalIgnored() {
        Rental completed = Rental.builder().status(RentalStatus.COMPLETED)
                .dateFrom(LocalDate.of(2026, 8, 5)).dateTo(LocalDate.of(2026, 8, 15))
                .additionalFees(new ArrayList<>()).build();
        assertThat(client(new ArrayList<>(List.of(completed))).hasOverlappingRental(FROM, TO)).isFalse();
    }

    @Test
    void makeReservationWhenLicenceExpiresBeforeRentalEndThrowsIllegalArgument() {
        Client c = clientWithLicence(TO.minusDays(1));

        assertThatThrownBy(() -> c.makeReservation(FROM, TO, car, pickup, returnBranch))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("driving licence");
    }

    @Test
    void makeReservationWhenHasOverlappingRentalThrowsIllegalArgument() {
        Rental overlapping = Rental.builder().status(RentalStatus.RESERVED)
                .dateFrom(LocalDate.of(2026, 8, 5)).dateTo(LocalDate.of(2026, 8, 15))
                .additionalFees(new ArrayList<>()).build();
        Client c = Client.builder()
                .firstName("Jan").lastName("Kowalski").pesel("44051401458")
                .birthDate(LocalDate.of(1990, 1, 1))
                .address(address()).email("jan@example.com").phoneNumber("+48123456789")
                .drivingLicenceExpiryDate(TO.plusYears(1))
                .rentals(new ArrayList<>(List.of(overlapping))).build();

        assertThatThrownBy(() -> c.makeReservation(FROM, TO, car, pickup, returnBranch))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("overlapping rentals");
    }

    @Test
    void makeReservationSuccess() {
        Client c = clientWithLicence(TO.plusYears(1));

        Rental result = c.makeReservation(FROM, TO, car, pickup, returnBranch);

        assertThat(result.getStatus()).isEqualTo(RentalStatus.RESERVED);
        assertThat(result.getPickupBranch()).isEqualTo(pickup);
        assertThat(result.getReturnBranch()).isEqualTo(returnBranch);
        assertThat(c.getRentals()).containsExactly(result);
        assertThat(car.getRentals()).containsExactly(result);
    }

    @Test
    void addRentalNullRentalThrowsIllegalArgument() {
        assertThatThrownBy(() -> clientWithLicence(TO.plusYears(1)).addRental(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void addRentalSuccessSetsClientAndAddsToList() {
        Rental rental = Rental.builder().status(RentalStatus.RESERVED)
                .dateFrom(FROM).dateTo(TO).additionalFees(new ArrayList<>()).build();
        Client c = clientWithLicence(TO.plusYears(1));

        c.addRental(rental);

        assertThat(c.getRentals()).containsExactly(rental);
        assertThat(rental.getClient()).isEqualTo(c);
    }

    private Client clientWithLicence(LocalDate licenceExpiry) {
        return Client.builder()
                .firstName("Jan").lastName("Kowalski").pesel("44051401458")
                .birthDate(LocalDate.of(1990, 1, 1))
                .address(address()).email("jan@example.com").phoneNumber("+48123456789")
                .drivingLicenceExpiryDate(licenceExpiry)
                .rentals(new ArrayList<>()).build();
    }

    private Client client(List<Rental> rentals) {
        return Client.builder()
                .firstName("Jan").lastName("Kowalski").pesel("44051401458")
                .birthDate(LocalDate.of(1990, 1, 1))
                .address(address()).email("jan@example.com").phoneNumber("+48123456789")
                .drivingLicenceExpiryDate(LocalDate.now().plusYears(5))
                .rentals(rentals).build();
    }

    private Rental completedRental() {
        return Rental.builder().status(RentalStatus.COMPLETED)
                .dateFrom(LocalDate.of(2025, 1, 1)).dateTo(LocalDate.of(2025, 1, 5))
                .additionalFees(new ArrayList<>()).build();
    }

    private Address address() {
        return Address.builder().city("Warsaw").street("Main St")
                .zipCode("00-001").buildingNumber("1").build();
    }
}
