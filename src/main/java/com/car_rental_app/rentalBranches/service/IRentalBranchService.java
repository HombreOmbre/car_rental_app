package com.car_rental_app.rentalBranches.service;

import com.car_rental_app.cars.dtos.CarDto;
import com.car_rental_app.cars.payloads.CarPayload;
import com.car_rental_app.users.workers.payloads.WorkerPayload;

import java.util.List;

public interface IRentalBranchService {
    List<CarDto> getAvailableCars(Long branchId);
    void addCar(Long branchId, CarPayload carPayload);
    void removeCar(Long branchId, String registrationNumber);
    void addWorker(Long branchId, WorkerPayload workerPayload);
    void removeWorker(Long branchId, Long workerId);
}
