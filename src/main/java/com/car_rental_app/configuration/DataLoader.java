package com.car_rental_app.configuration;

import com.car_rental_app.adresses.Address;
import com.car_rental_app.cars.entities.*;
import com.car_rental_app.cars.repository.CarRepository;
import com.car_rental_app.rentalBranches.entities.RentalBranch;
import com.car_rental_app.rentalBranches.repositories.RentalBranchRepository;
import com.car_rental_app.rentalCompanies.entities.RentalCompany;
import com.car_rental_app.rentalCompanies.repository.RentalCompanyRepository;
import com.car_rental_app.rentals.additionalFees.entities.AdditionalFee;
import com.car_rental_app.rentals.additionalFees.entities.FeeType;
import com.car_rental_app.rentals.additionalFees.repositories.AdditionalFeeRepository;
import com.car_rental_app.rentals.entities.Rental;
import com.car_rental_app.rentals.entities.RentalStatus;
import com.car_rental_app.rentals.repository.RentalRepository;
import com.car_rental_app.users.clients.entities.Client;
import com.car_rental_app.users.clients.repository.ClientRepository;
import com.car_rental_app.users.workers.employees.entities.Employee;
import com.car_rental_app.users.workers.employees.repository.EmployeeRepository;
import com.car_rental_app.users.workers.entities.EmploymentType;
import com.car_rental_app.users.workers.managers.entities.Manager;
import com.car_rental_app.users.workers.managers.repositories.ManagerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final RentalCompanyRepository companyRepository;
    private final RentalBranchRepository  branchRepository;
    private final CarRepository           carRepository;
    private final ClientRepository        clientRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (companyRepository.count() > 0) {
            return;
        }

        List<RentalBranch> branches = seedCompaniesAndBranches();
        List<Car> coupes   = seedCoupes(branches);
        seedSuvs(branches);
        seedSedans(branches);
        seedVans(branches);
        List<Client> clients  = seedClients();
    }

    private List<RentalBranch> seedCompaniesAndBranches() {
        record Co(String name, String nip, String email, String phone,
                  String city, String street, String zip, String building,
                  String code) {}

        List<Co> data = List.of(
            new Co("AutoRent Sp. z o.o.",
                    "5252344078",
                    "biuro@autorent.pl",
                    "+48100000001",
                   "Warszawa",
                    "Jerozolimskie",
                    "00-001",
                    "44",
                    "AUT-001"),

            new Co("RentaCar S.A.",
                    "1122334458",
                    "kontakt@rentacar.pl",
                    "+48200000002",
                   "Kraków",
                    "ul. Floriańska",
                    "31-001",
                    "20",
                    "REN-001"),

            new Co("SpeedWay Sp. z o.o.",
                    "9988776652",
                    "info@speedway.pl",
                    "+48300000003",
                   "Gdańsk",
                    "ul. Długa",
                    "80-001",
                    "7",
                    "SPE-001"),

            new Co("MotoPlus Sp. z o.o.",
                    "7654321092",
                    "biuro@motoplus.pl",
                    "+48400000004",
                   "Wrocław",
                    "ul. Świdnicka",
                    "50-001",
                    "3",
                    "MOT-001"),

            new Co("CarHub S.A.",
                    "3456789013",
                    "hello@carhub.pl",
                    "+48500000005",
                   "Poznań",
                    "ul. Półwiejska",
                    "60-001",
                    "11",
                    "CAR-001")
        );

        List<RentalCompany> companies = new ArrayList<>();
        List<RentalBranch> branches = new ArrayList<>();
        for (Co co : data) {
            RentalCompany company = companyRepository.save(
                RentalCompany.builder()
                        .name(co.name())
                        .NIP(co.nip())
                        .email(co.email())
                        .phoneNumbers(new ArrayList<>(List.of(co.phone())))
                        .address(addr(co.city(), co.street(), co.zip(), co.building()))
                        .build()
            );
            companies.add(company);
            branches.add(branchRepository.save(
                RentalBranch.builder()
                        .branchCode(co.code())
                        .openFrom(LocalTime.of(8, 0))
                        .openTo(LocalTime.of(20, 0))
                        .address(addr(co.city(), "ul. Oddziałowa", co.zip(), "1"))
                        .rentalCompany(company)
                        .build()
            ));
        }

        record Br(int co, String code, String city, String street, String zip, String building) {}

        List<Br> extra = List.of(
            new Br(0, "AUT-002", "Łódź",    "ul. Piotrkowska",   "90-001", "120"),
            new Br(0, "AUT-003", "Lublin",  "ul. Krakowskie",    "20-001", "8"  ),
            new Br(1, "REN-002", "Warszawa","ul. Marszałkowska", "00-001", "12" ),
            new Br(2, "SPE-002", "Sopot",   "ul. Monte Cassino", "81-759", "3"  )
        );

        for (Br br : extra) {
            branches.add(branchRepository.save(
                RentalBranch.builder()
                        .branchCode(br.code())
                        .openFrom(LocalTime.of(8, 0))
                        .openTo(LocalTime.of(20, 0))
                        .address(addr(br.city(), br.street(), br.zip(), br.building()))
                        .rentalCompany(companies.get(br.co()))
                        .build()
            ));
        }

        return branches;
    }

    private List<Car> seedCoupes(List<RentalBranch> b) {
        return carRepository.saveAll(List.of(
            Coupe.builder()
                    .brand("BMW")
                    .model("4 Series")
                    .registrationNumber("WA12345")
                    .dateOfPurchase(d(2021, 3, 10))
                    .status(CarStatus.AVAILABLE)
                    .isElectric(false)
                    .gearbox(GearboxType.AUTOMATIC)
                    .price(new BigDecimal("150.00"))
                    .isConvertible(false)
                    .rentalBranch(b.get(0))
                    .build(),

            Coupe.builder()
                    .brand("Audi")
                    .model("A5 Sportback")
                    .registrationNumber("KR12345")
                    .dateOfPurchase(d(2020, 6, 15))
                    .status(CarStatus.AVAILABLE)
                    .isElectric(false)
                    .gearbox(GearboxType.AUTOMATIC)
                    .price(new BigDecimal("160.00"))
                    .isConvertible(true)
                    .rentalBranch(b.get(1))
                    .build(),

            Coupe.builder().brand("Mercedes")
                    .model("C-Class Coupe")
                    .registrationNumber("GD12345")
                    .dateOfPurchase(d(2022, 1, 20))
                    .status(CarStatus.AVAILABLE)
                    .isElectric(false)
                    .gearbox(GearboxType.AUTOMATIC)
                    .price(new BigDecimal("180.00"))
                    .isConvertible(false)
                    .rentalBranch(b.get(2))
                    .build(),

            Coupe.builder()
                    .brand("Porsche")
                    .model("718 Cayman")
                    .registrationNumber("WR12345")
                    .dateOfPurchase(d(2023, 5, 5))
                    .status(CarStatus.AVAILABLE)
                    .isElectric(false)
                    .gearbox(GearboxType.MANUAL)
                    .price(new BigDecimal("300.00"))
                    .isConvertible(false)
                    .rentalBranch(b.get(3))
                    .build(),

            Coupe.builder()
                    .brand("Ford")
                    .model("Mustang")
                    .registrationNumber("PO12345")
                    .dateOfPurchase(d(2021, 9, 30))
                    .status(CarStatus.AVAILABLE)
                    .isElectric(false)
                    .gearbox(GearboxType.MANUAL)
                    .price(new BigDecimal("200.00"))
                    .isConvertible(true)
                    .rentalBranch(b.get(4))
                    .build(),

            Coupe.builder()
                    .brand("Mazda")
                    .model("MX-5")
                    .registrationNumber("LD00001")
                    .dateOfPurchase(d(2021, 8, 15))
                    .status(CarStatus.AVAILABLE)
                    .isElectric(false)
                    .gearbox(GearboxType.MANUAL)
                    .price(new BigDecimal("140.00"))
                    .isConvertible(true)
                    .rentalBranch(b.get(5))
                    .build(),

            Coupe.builder()
                    .brand("Audi")
                    .model("TT")
                    .registrationNumber("LU00001")
                    .dateOfPurchase(d(2022, 3, 10))
                    .status(CarStatus.AVAILABLE)
                    .isElectric(false)
                    .gearbox(GearboxType.AUTOMATIC)
                    .price(new BigDecimal("175.00"))
                    .isConvertible(false)
                    .rentalBranch(b.get(6))
                    .build(),

            Coupe.builder()
                    .brand("Mercedes")
                    .model("SLC")
                    .registrationNumber("WW00001")
                    .dateOfPurchase(d(2022, 8, 20))
                    .status(CarStatus.AVAILABLE)
                    .isElectric(false)
                    .gearbox(GearboxType.AUTOMATIC)
                    .price(new BigDecimal("250.00"))
                    .isConvertible(true)
                    .rentalBranch(b.get(7))
                    .build(),

            Coupe.builder()
                    .brand("BMW")
                    .model("4 Series Cabrio")
                    .registrationNumber("SO00001")
                    .dateOfPurchase(d(2023, 5, 1))
                    .status(CarStatus.AVAILABLE)
                    .isElectric(false)
                    .gearbox(GearboxType.AUTOMATIC)
                    .price(new BigDecimal("230.00"))
                    .isConvertible(true)
                    .rentalBranch(b.get(8))
                    .build()
        ));
    }

    private void seedSuvs(List<RentalBranch> b) {
        carRepository.saveAll(List.of(
            Suv.builder()
                    .brand("Toyota")
                    .model("RAV4")
                    .registrationNumber("WA23456")
                    .dateOfPurchase(d(2022, 2, 14))
                    .status(CarStatus.AVAILABLE)
                    .isElectric(false)
                    .gearbox(GearboxType.AUTOMATIC)
                    .price(new BigDecimal("120.00"))
                    .offRoadLevel(OffRoadLevel.LOW)
                    .rentalBranch(b.get(0))
                    .build(),

            Suv.builder()
                    .brand("Jeep")
                    .model("Wrangler")
                    .registrationNumber("KR23456")
                    .dateOfPurchase(d(2021, 7, 7))
                    .status(CarStatus.AVAILABLE)
                    .isElectric(false).gearbox(GearboxType.MANUAL)
                    .price(new BigDecimal("180.00"))
                    .offRoadLevel(OffRoadLevel.HIGH)
                    .rentalBranch(b.get(1))
                    .build(),

            Suv.builder()
                    .brand("Volvo")
                    .model("XC90")
                    .registrationNumber("GD23456")
                    .dateOfPurchase(d(2023, 3, 18))
                    .status(CarStatus.AVAILABLE)
                    .isElectric(true)
                    .gearbox(GearboxType.AUTOMATIC)
                    .price(new BigDecimal("200.00"))
                    .offRoadLevel(OffRoadLevel.MEDIUM)
                    .rentalBranch(b.get(2))
                    .build(),

            Suv.builder()
                    .brand("BMW")
                    .model("X5")
                    .registrationNumber("WR23456")
                    .dateOfPurchase(d(2022, 11, 11))
                    .status(CarStatus.SERVICE)
                    .isElectric(false).gearbox(GearboxType.AUTOMATIC)
                    .price(new BigDecimal("220.00"))
                    .offRoadLevel(OffRoadLevel.MEDIUM)
                    .rentalBranch(b.get(3))
                    .build(),

            Suv.builder()
                    .brand("Ford")
                    .model("Explorer")
                    .registrationNumber("PO23456")
                    .dateOfPurchase(d(2020, 4, 22))
                    .status(CarStatus.AVAILABLE)
                    .isElectric(false)
                    .gearbox(GearboxType.AUTOMATIC)
                    .price(new BigDecimal("140.00"))
                    .offRoadLevel(OffRoadLevel.LOW)
                    .rentalBranch(b.get(4))
                    .build(),

            Suv.builder()
                    .brand("Honda")
                    .model("CR-V")
                    .registrationNumber("LD00002")
                    .dateOfPurchase(d(2023, 1, 8))
                    .status(CarStatus.AVAILABLE)
                    .isElectric(true)
                    .gearbox(GearboxType.AUTOMATIC)
                    .price(new BigDecimal("160.00"))
                    .offRoadLevel(OffRoadLevel.MEDIUM)
                    .rentalBranch(b.get(5))
                    .build(),

            Suv.builder()
                    .brand("Nissan")
                    .model("Qashqai")
                    .registrationNumber("LU00002")
                    .dateOfPurchase(d(2022, 6, 14))
                    .status(CarStatus.AVAILABLE)
                    .isElectric(false)
                    .gearbox(GearboxType.MANUAL)
                    .price(new BigDecimal("115.00"))
                    .offRoadLevel(OffRoadLevel.LOW)
                    .rentalBranch(b.get(6))
                    .build(),

            Suv.builder()
                    .brand("Kia")
                    .model("Sportage")
                    .registrationNumber("WW00002")
                    .dateOfPurchase(d(2022, 10, 5))
                    .status(CarStatus.AVAILABLE)
                    .isElectric(false)
                    .gearbox(GearboxType.AUTOMATIC)
                    .price(new BigDecimal("125.00"))
                    .offRoadLevel(OffRoadLevel.LOW)
                    .rentalBranch(b.get(7))
                    .build(),

            Suv.builder()
                    .brand("Lexus")
                    .model("RX")
                    .registrationNumber("SO00002")
                    .dateOfPurchase(d(2023, 2, 28))
                    .status(CarStatus.AVAILABLE)
                    .isElectric(true)
                    .gearbox(GearboxType.AUTOMATIC)
                    .price(new BigDecimal("210.00"))
                    .offRoadLevel(OffRoadLevel.MEDIUM)
                    .rentalBranch(b.get(8))
                    .build()
        ));
    }

    private void seedSedans(List<RentalBranch> b) {
        carRepository.saveAll(List.of(
            Sedan.builder()
                    .brand("Mercedes")
                    .model("E-Class")
                    .registrationNumber("WA34567")
                    .dateOfPurchase(d(2023, 1, 5))
                    .status(CarStatus.AVAILABLE)
                    .isElectric(false)
                    .gearbox(GearboxType.AUTOMATIC)
                    .price(new BigDecimal("200.00"))
                    .executiveLevel(5)
                    .rentalBranch(b.get(0))
                    .build(),

            Sedan.builder()
                    .brand("BMW")
                    .model("5 Series")
                    .registrationNumber("KR34567")
                    .dateOfPurchase(d(2022, 8, 19))
                    .status(CarStatus.AVAILABLE)
                    .isElectric(false)
                    .gearbox(GearboxType.AUTOMATIC)
                    .price(new BigDecimal("190.00"))
                    .executiveLevel(4)
                    .rentalBranch(b.get(1))
                    .build(),

            Sedan.builder()
                    .brand("Audi")
                    .model("A6")
                    .registrationNumber("GD34567")
                    .dateOfPurchase(d(2021, 5, 3))
                    .status(CarStatus.AVAILABLE)
                    .isElectric(false)
                    .gearbox(GearboxType.AUTOMATIC)
                    .price(new BigDecimal("170.00"))
                    .executiveLevel(4)
                    .rentalBranch(b.get(2)).
                    build(),

            Sedan.builder()
                    .brand("Toyota")
                    .model("Camry")
                    .registrationNumber("WR34567")
                    .dateOfPurchase(d(2020, 12, 12))
                    .status(CarStatus.AVAILABLE)
                    .isElectric(true)
                    .gearbox(GearboxType.AUTOMATIC)
                    .price(new BigDecimal("110.00"))
                    .executiveLevel(2)
                    .rentalBranch(b.get(3))
                    .build(),

            Sedan.builder()
                    .brand("Skoda")
                    .model("Octavia")
                    .registrationNumber("PO34567")
                    .dateOfPurchase(d(2023, 6, 28))
                    .status(CarStatus.AVAILABLE)
                    .isElectric(false)
                    .gearbox(GearboxType.MANUAL)
                    .price(new BigDecimal("90.00"))
                    .executiveLevel(1)
                    .rentalBranch(b.get(4))
                    .build(),

            Sedan.builder()
                    .brand("BMW")
                    .model("3 Series")
                    .registrationNumber("LD00003")
                    .dateOfPurchase(d(2022, 9, 12))
                    .status(CarStatus.AVAILABLE)
                    .isElectric(false)
                    .gearbox(GearboxType.AUTOMATIC)
                    .price(new BigDecimal("220.00"))
                    .executiveLevel(4)
                    .rentalBranch(b.get(5))
                    .build(),

            Sedan.builder()
                    .brand("Volkswagen")
                    .model("Passat")
                    .registrationNumber("LU00003")
                    .dateOfPurchase(d(2022, 7, 17))
                    .status(CarStatus.AVAILABLE)
                    .isElectric(false)
                    .gearbox(GearboxType.AUTOMATIC)
                    .price(new BigDecimal("145.00"))
                    .executiveLevel(3)
                    .rentalBranch(b.get(6))
                    .build(),

            Sedan.builder()
                    .brand("Toyota")
                    .model("Camry")
                    .registrationNumber("WW00003")
                    .dateOfPurchase(d(2023, 2, 14))
                    .status(CarStatus.AVAILABLE)
                    .isElectric(true)
                    .gearbox(GearboxType.AUTOMATIC)
                    .price(new BigDecimal("165.00"))
                    .executiveLevel(3)
                    .rentalBranch(b.get(7))
                    .build(),

            Sedan.builder()
                    .brand("Lexus")
                    .model("ES")
                    .registrationNumber("SO00003")
                    .dateOfPurchase(d(2023, 4, 11))
                    .status(CarStatus.AVAILABLE)
                    .isElectric(true)
                    .gearbox(GearboxType.AUTOMATIC)
                    .price(new BigDecimal("195.00"))
                    .executiveLevel(5)
                    .rentalBranch(b.get(8))
                    .build()
        ));
    }

    private void seedVans(List<RentalBranch> b) {
        carRepository.saveAll(List.of(
            Van.builder()
                    .brand("Volkswagen")
                    .model("Transporter")
                    .registrationNumber("WA45678")
                    .dateOfPurchase(d(2021, 10, 10))
                    .status(CarStatus.AVAILABLE)
                    .isElectric(false)
                    .gearbox(GearboxType.MANUAL)
                    .price(new BigDecimal("100.00"))
                    .maxLoadWeight(1000.0)
                    .rentalBranch(b.get(0))
                    .build(),

            Van.builder()
                    .brand("Ford")
                    .model("Transit")
                    .registrationNumber("KR45678")
                    .dateOfPurchase(d(2022, 4, 4))
                    .status(CarStatus.AVAILABLE)
                    .isElectric(false).
                    gearbox(GearboxType.MANUAL)
                    .price(new BigDecimal("110.00"))
                    .maxLoadWeight(1200.0)
                    .rentalBranch(b.get(1))
                    .build(),

            Van.builder()
                    .brand("Mercedes")
                    .model("Sprinter")
                    .registrationNumber("GD45678")
                    .dateOfPurchase(d(2023, 2, 17))
                    .status(CarStatus.AVAILABLE)
                    .isElectric(false)
                    .gearbox(GearboxType.MANUAL)
                    .price(new BigDecimal("130.00"))
                    .maxLoadWeight(1500.0)
                    .rentalBranch(b.get(2))
                    .build(),

            Van.builder()
                    .brand("Renault")
                    .model("Master")
                    .registrationNumber("WR45678")
                    .dateOfPurchase(d(2020, 8, 8))
                    .status(CarStatus.AVAILABLE)
                    .isElectric(false)
                    .gearbox(GearboxType.MANUAL)
                    .price(new BigDecimal("95.00"))
                    .maxLoadWeight(900.0)
                    .rentalBranch(b.get(3))
                    .build(),

            Van.builder()
                    .brand("Peugeot")
                    .model("Boxer")
                    .registrationNumber("PO45678")
                    .dateOfPurchase(d(2021, 12, 31))
                    .status(CarStatus.AVAILABLE)
                    .isElectric(false)
                    .gearbox(GearboxType.MANUAL)
                    .price(new BigDecimal("85.00"))
                    .maxLoadWeight(800.0)
                    .rentalBranch(b.get(4))
                    .build(),

            Van.builder()
                    .brand("Citroen")
                    .model("Jumper")
                    .registrationNumber("LD00004")
                    .dateOfPurchase(d(2020, 11, 20))
                    .status(CarStatus.AVAILABLE)
                    .isElectric(false)
                    .gearbox(GearboxType.MANUAL)
                    .price(new BigDecimal("95.00"))
                    .maxLoadWeight(1100.0)
                    .rentalBranch(b.get(5))
                    .build(),

            Van.builder()
                    .brand("Opel")
                    .model("Movano")
                    .registrationNumber("LU00004")
                    .dateOfPurchase(d(2021, 4, 25))
                    .status(CarStatus.AVAILABLE)
                    .isElectric(false)
                    .gearbox(GearboxType.MANUAL)
                    .price(new BigDecimal("105.00"))
                    .maxLoadWeight(1300.0)
                    .rentalBranch(b.get(6))
                    .build(),

            Van.builder()
                    .brand("Fiat")
                    .model("Ducato")
                    .registrationNumber("WW00004")
                    .dateOfPurchase(d(2021, 3, 30))
                    .status(CarStatus.AVAILABLE)
                    .isElectric(false)
                    .gearbox(GearboxType.MANUAL)
                    .price(new BigDecimal("90.00"))
                    .maxLoadWeight(950.0)
                    .rentalBranch(b.get(7))
                    .build(),

            Van.builder()
                    .brand("Mercedes")
                    .model("Sprinter")
                    .registrationNumber("SO00004")
                    .dateOfPurchase(d(2022, 6, 6))
                    .status(CarStatus.AVAILABLE)
                    .isElectric(false)
                    .gearbox(GearboxType.MANUAL)
                    .price(new BigDecimal("120.00"))
                    .maxLoadWeight(1400.0)
                    .rentalBranch(b.get(8))
                    .build()
        ));
    }

    private List<Client> seedClients() {
        return clientRepository.saveAll(List.of(
            Client.builder()
                    .firstName("Jan")
                    .secondName("Marek")
                    .lastName("Kowalski")
                    .pesel("44051401458")
                    .birthDate(d(1944, 5, 14))
                    .address(addr("Warszawa", "al. Ujazdowskie", "00-478", "13"))
                    .email("jan.kowalski@email.pl").phoneNumber("+48100000011")
                    .drivingLicenceExpiryDate(d(2030, 1, 1))
                    .build(),

            Client.builder()
                    .firstName("Anna")
                    .lastName("Nowak")
                    .pesel("85062000827")
                    .birthDate(d(1985, 6, 20))
                    .address(addr("Kraków", "Floriańska", "31-021", "5"))
                    .email("anna.nowak@email.pl").phoneNumber("+48100000012")
                    .drivingLicenceExpiryDate(d(2028, 6, 30))
                    .build(),

            Client.builder()
                    .firstName("Marta")
                    .lastName("Wiśniewska")
                    .pesel("92071400122")
                    .birthDate(d(1992, 7, 14))
                    .address(addr("Gdańsk", "Długa", "80-831", "12"))
                    .email("marta.wisniewski@email.pl")
                    .phoneNumber("+48100000013")
                    .drivingLicenceExpiryDate(d(2029, 3, 15))
                    .build(),

            Client.builder()
                    .firstName("Piotr")
                    .secondName("Adam")
                    .lastName("Wójcik")
                    .pesel("80022800114")
                    .birthDate(d(1980, 2, 28))
                    .address(addr("Wrocław", "Świdnicka", "50-066", "8"))
                    .email("piotr.wojcik@email.pl")
                    .phoneNumber("+48100000014")
                    .drivingLicenceExpiryDate(d(2027, 9, 20))
                    .build(),

            Client.builder()
                    .firstName("Katarzyna")
                    .lastName("Lewandowska")
                    .pesel("95011101028")
                    .birthDate(d(1995, 1, 11))
                    .address(addr("Poznań", "ul. Półwiejska", "61-888", "3A"))
                    .email("katarzyna.lewandowska@email.pl")
                    .phoneNumber("+48100000015")
                    .drivingLicenceExpiryDate(d(2031, 12, 31))
                    .build()
        ));
    }

    private Address addr(String city, String street, String zip, String building) {
        return Address.builder()
                .city(city)
                .street(street)
                .zipCode(zip)
                .buildingNumber(building)
                .build();
    }

    private LocalDate d(int year, int month, int day) {
        return LocalDate.of(year, month, day);
    }
}
