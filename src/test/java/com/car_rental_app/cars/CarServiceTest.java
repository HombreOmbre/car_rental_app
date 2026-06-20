package com.car_rental_app.cars;

import com.car_rental_app.cars.dtos.CarDto;
import com.car_rental_app.cars.entities.*;
import com.car_rental_app.cars.payloads.CarPayload;
import com.car_rental_app.cars.payloads.CarStatusPayload;
import com.car_rental_app.cars.payloads.CarType;
import com.car_rental_app.cars.repository.CarRepository;
import com.car_rental_app.cars.service.CarService;
import com.car_rental_app.exceptions.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CarServiceTest {

    @Mock
    private CarRepository carRepository;

    @InjectMocks
    private CarService carService;

    @Test
    void changeCarStatusWhenCarNotFoundThrowsResourceNotFoundException() {
        when(carRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> carService.changeCarStatus(1L, new CarStatusPayload("WA1234A", CarStatus.SERVICE)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void changeCarStatusWhenRegistrationMismatchThrowsIllegalArgument() {
        Coupe car = coupeWith("WA1234A", CarStatus.AVAILABLE);
        when(carRepository.findById(1L)).thenReturn(Optional.of(car));

        assertThatThrownBy(() -> carService.changeCarStatus(1L, new CarStatusPayload("WA9999B", CarStatus.SERVICE)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void changeCarStatusSuccessSavesCarWithNewStatus() {
        Coupe car = coupeWith("WA1234A", CarStatus.AVAILABLE);
        when(carRepository.findById(1L)).thenReturn(Optional.of(car));

        carService.changeCarStatus(1L, new CarStatusPayload("WA1234A", CarStatus.SERVICE));

        assertThat(car.getStatus()).isEqualTo(CarStatus.SERVICE);
        verify(carRepository).save(car);
    }

    @Test
    void carToCarDtoForCoupe() {
        CarDto dto = CarService.carToCarDto(coupeWith("WA1234A", CarStatus.AVAILABLE));

        assertThat(dto.getCarType()).isEqualTo(CarType.COUPE);
        assertThat(dto.getIsConvertible()).isFalse();
    }

    @Test
    void carToCarDtoForSedan() {
        CarDto dto = CarService.carToCarDto(sedanWith(3));

        assertThat(dto.getCarType()).isEqualTo(CarType.SEDAN);
        assertThat(dto.getExecutiveLevel()).isEqualTo(3);
    }

    @Test
    void carToCarDtoForSuv() {
        CarDto dto = CarService.carToCarDto(suvWith(OffRoadLevel.HIGH));

        assertThat(dto.getCarType()).isEqualTo(CarType.SUV);
        assertThat(dto.getOffRoadLevel()).isEqualTo(OffRoadLevel.HIGH);
    }

    @Test
    void carToCarDtoForVan() {
        CarDto dto = CarService.carToCarDto(vanWith(500.0));

        assertThat(dto.getCarType()).isEqualTo(CarType.VAN);
        assertThat(dto.getMaxLoadWeight()).isEqualTo(500.0);
    }

    @Test
    void carFactorySedanWhenNullExecutiveLevelThrowsIllegalArgument() {
        CarPayload p = carPayload(CarType.SEDAN);
        p.setExecutiveLevel(null);

        assertThatThrownBy(() -> CarService.carFactoryBaseOnCarType(p))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Executive level is required");
    }

    @Test
    void carFactorySedanWhenLevelOutOfRangeThrowsIllegalArgument() {
        CarPayload p = carPayload(CarType.SEDAN);
        p.setExecutiveLevel(6);

        assertThatThrownBy(() -> CarService.carFactoryBaseOnCarType(p))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("between 1 and 5");
    }

    @Test
    void carFactorySedanValid() {
        CarPayload p = carPayload(CarType.SEDAN);
        p.setExecutiveLevel(3);

        Car car = CarService.carFactoryBaseOnCarType(p);

        assertThat(car).isInstanceOf(Sedan.class);
        assertThat(((Sedan) car).getExecutiveLevel()).isEqualTo(3);
    }

    @Test
    void carFactorySuvWhenNullOffRoadLevelThrowsIllegalArgument() {
        CarPayload p = carPayload(CarType.SUV);
        p.setOffRoadLevel(null);

        assertThatThrownBy(() -> CarService.carFactoryBaseOnCarType(p))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("OffRoad level is required");
    }

    @Test
    void carFactorySuvValid() {
        CarPayload p = carPayload(CarType.SUV);
        p.setOffRoadLevel(OffRoadLevel.HIGH);

        Car car = CarService.carFactoryBaseOnCarType(p);

        assertThat(car).isInstanceOf(Suv.class);
        assertThat(((Suv) car).getOffRoadLevel()).isEqualTo(OffRoadLevel.HIGH);
    }

    @Test
    void carFactoryVanWhenNullMaxLoadWeightThrowsIllegalArgument() {
        CarPayload p = carPayload(CarType.VAN);
        p.setMaxLoadWeight(null);

        assertThatThrownBy(() -> CarService.carFactoryBaseOnCarType(p))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Max load weight is required");
    }

    @Test
    void carFactoryVanWhenWeightIsZeroThrowsIllegalArgument() {
        CarPayload p = carPayload(CarType.VAN);
        p.setMaxLoadWeight(0.0);

        assertThatThrownBy(() -> CarService.carFactoryBaseOnCarType(p))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("bigger than 0");
    }

    @Test
    void carFactoryVanValid() {
        CarPayload p = carPayload(CarType.VAN);
        p.setMaxLoadWeight(500.0);

        Car car = CarService.carFactoryBaseOnCarType(p);

        assertThat(car).isInstanceOf(Van.class);
        assertThat(((Van) car).getMaxLoadWeight()).isEqualTo(500.0);
    }

    @Test
    void carFactoryCoupeWhenNullIsConvertibleThrowsIllegalArgument() {
        CarPayload p = carPayload(CarType.COUPE);
        p.setIsConvertible(null);

        assertThatThrownBy(() -> CarService.carFactoryBaseOnCarType(p))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("IsConvertible is required");
    }

    @Test
    void carFactoryCoupeValid() {
        CarPayload p = carPayload(CarType.COUPE);
        p.setIsConvertible(true);

        Car car = CarService.carFactoryBaseOnCarType(p);

        assertThat(car).isInstanceOf(Coupe.class);
        assertThat(((Coupe) car).getIsConvertible()).isTrue();
    }

    private Coupe coupeWith(String reg, CarStatus status) {
        return Coupe.builder()
                .brand("BMW").model("4 Series").registrationNumber(reg)
                .dateOfPurchase(LocalDate.of(2022, 1, 1)).status(status)
                .isElectric(false).gearbox(GearboxType.AUTOMATIC)
                .price(new BigDecimal("200.00")).isConvertible(false).build();
    }

    private Sedan sedanWith(int level) {
        return Sedan.builder()
                .brand("Mercedes").model("E-Class").registrationNumber("WA1234A")
                .dateOfPurchase(LocalDate.of(2022, 1, 1)).status(CarStatus.AVAILABLE)
                .isElectric(false).gearbox(GearboxType.AUTOMATIC)
                .price(new BigDecimal("200.00")).executiveLevel(level).build();
    }

    private Suv suvWith(OffRoadLevel level) {
        return Suv.builder()
                .brand("Toyota").model("Land Cruiser").registrationNumber("WA1234A")
                .dateOfPurchase(LocalDate.of(2022, 1, 1)).status(CarStatus.AVAILABLE)
                .isElectric(false).gearbox(GearboxType.AUTOMATIC)
                .price(new BigDecimal("200.00")).offRoadLevel(level).build();
    }

    private Van vanWith(double weight) {
        return Van.builder()
                .brand("Ford").model("Transit").registrationNumber("WA1234A")
                .dateOfPurchase(LocalDate.of(2022, 1, 1)).status(CarStatus.AVAILABLE)
                .isElectric(false).gearbox(GearboxType.MANUAL)
                .price(new BigDecimal("200.00")).maxLoadWeight(weight).build();
    }

    private CarPayload carPayload(CarType carType) {
        CarPayload p = new CarPayload();
        p.setCarType(carType);
        p.setRegistrationNumber("WA1234A");
        p.setBrand("BMW");
        p.setModel("X5");
        p.setDateOfPurchase(LocalDate.of(2022, 1, 1));
        p.setStatus(CarStatus.AVAILABLE);
        p.setIsElectric(false);
        p.setGearbox(GearboxType.AUTOMATIC);
        p.setPrice(new BigDecimal("200.00"));
        return p;
    }
}
