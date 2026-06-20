package com.car_rental_app.cars.service;

import com.car_rental_app.cars.dtos.CarDto;
import com.car_rental_app.cars.entities.*;
import com.car_rental_app.cars.payloads.CarPayload;
import com.car_rental_app.cars.payloads.CarStatusPayload;
import com.car_rental_app.cars.payloads.CarType;
import com.car_rental_app.cars.repository.CarRepository;
import com.car_rental_app.exceptions.ResourceNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CarService
    implements ICarService {
    private final CarRepository carRepository;

    public CarService(CarRepository carRepository) {
        this.carRepository = carRepository;
    }

    @Override
    public void changeCarStatus(Long carId, CarStatusPayload carStatusPayload) {
        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new ResourceNotFoundException("Car not found: " + carId));

        if (!car.getRegistrationNumber().equalsIgnoreCase(carStatusPayload.getRegistrationNumber())) {
            throw new IllegalArgumentException("Car with id: " + carId + " has different registration number.");
        }

        car.changeCarStatus(carStatusPayload.getStatus());

        carRepository.save(car);
    }

    public static CarDto carToCarDto(Car car) {
        CarDto.CarDtoBuilder carDto = CarDto.builder()
                .id(car.getId())
                .registrationNumber(car.getRegistrationNumber())
                .brand(car.getBrand())
                .model(car.getModel())
                .status(car.getStatus())
                .isElectric(car.getIsElectric())
                .gearbox(car.getGearbox())
                .price(car.getPrice());

        switch (car) {
            case Coupe coupe -> {
                return carDto
                        .isConvertible(coupe.getIsConvertible())
                        .carType(CarType.COUPE)
                        .build();
            }
            case Sedan sedan -> {
                return carDto
                        .executiveLevel(sedan.getExecutiveLevel())
                        .carType(CarType.SEDAN)
                        .build();
            }
            case Suv suv -> {
                return carDto
                        .offRoadLevel(suv.getOffRoadLevel())
                        .carType(CarType.SUV)
                        .build();
            }
            case Van van -> {
                return carDto
                        .maxLoadWeight(van.getMaxLoadWeight())
                        .carType(CarType.VAN)
                        .build();
            }
            default -> throw new IllegalArgumentException("There is no such car type");
        }
    }

    public static Car carFactoryBaseOnCarType(CarPayload carPayload) {
        return switch (carPayload.getCarType()) {
            case CarType.SEDAN -> {
                if (carPayload.getExecutiveLevel() == null) {
                    throw new IllegalArgumentException("Executive level is required for sedan.");
                }

                if (carPayload.getExecutiveLevel() < 1 || carPayload.getExecutiveLevel() > 5) {
                    throw new IllegalArgumentException("Executive level is must be between 1 and 5.");
                }

                yield  Sedan.builder()
                        .registrationNumber(carPayload.getRegistrationNumber())
                        .brand(carPayload.getBrand())
                        .model(carPayload.getModel())
                        .dateOfPurchase(carPayload.getDateOfPurchase())
                        .status(carPayload.getStatus())
                        .isElectric(carPayload.getIsElectric())
                        .gearbox(carPayload.getGearbox())
                        .price(carPayload.getPrice())
                        .executiveLevel(carPayload.getExecutiveLevel())
                        .build();
            }

            case CarType.SUV -> {
                if (carPayload.getOffRoadLevel() == null) {
                    throw new IllegalArgumentException("OffRoad level is required for Suv.");
                }

                yield  Suv.builder()
                        .registrationNumber(carPayload.getRegistrationNumber())
                        .brand(carPayload.getBrand())
                        .model(carPayload.getModel())
                        .dateOfPurchase(carPayload.getDateOfPurchase())
                        .status(carPayload.getStatus())
                        .isElectric(carPayload.getIsElectric())
                        .gearbox(carPayload.getGearbox())
                        .price(carPayload.getPrice())
                        .offRoadLevel(carPayload.getOffRoadLevel())
                        .build();
            }

            case CarType.VAN -> {
                if (carPayload.getMaxLoadWeight() == null) {
                    throw new IllegalArgumentException("Max load weight is required for Van.");
                }

                if (carPayload.getMaxLoadWeight() <= 0.0) {
                    throw new IllegalArgumentException("Max load weight must be bigger than 0.");
                }

                yield  Van.builder()
                        .registrationNumber(carPayload.getRegistrationNumber())
                        .brand(carPayload.getBrand())
                        .model(carPayload.getModel())
                        .dateOfPurchase(carPayload.getDateOfPurchase())
                        .status(carPayload.getStatus())
                        .isElectric(carPayload.getIsElectric())
                        .gearbox(carPayload.getGearbox())
                        .price(carPayload.getPrice())
                        .maxLoadWeight(carPayload.getMaxLoadWeight())
                        .build();
            }

            case CarType.COUPE -> {
                if (carPayload.getIsConvertible() == null) {
                    throw new IllegalArgumentException("IsConvertible is required for Coupe.");
                }

                yield  Coupe.builder()
                        .registrationNumber(carPayload.getRegistrationNumber())
                        .brand(carPayload.getBrand())
                        .model(carPayload.getModel())
                        .dateOfPurchase(carPayload.getDateOfPurchase())
                        .status(carPayload.getStatus())
                        .isElectric(carPayload.getIsElectric())
                        .gearbox(carPayload.getGearbox())
                        .price(carPayload.getPrice())
                        .isConvertible(carPayload.getIsConvertible())
                        .build();
            }

            default -> throw new IllegalArgumentException("Wrong CarType.");
        };
    }
}
