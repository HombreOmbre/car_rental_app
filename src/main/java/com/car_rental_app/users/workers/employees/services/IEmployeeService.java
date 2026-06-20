package com.car_rental_app.users.workers.employees.services;

import com.car_rental_app.rentals.dtos.RentalDto;
import com.car_rental_app.users.workers.employees.payloads.PickupRentalPayload;
import com.car_rental_app.users.workers.employees.payloads.ReturnRentalPayload;

public interface IEmployeeService {
    RentalDto processPickup(Long employeeId, PickupRentalPayload processRentalPayload);
    RentalDto processReturn(Long employeeId, ReturnRentalPayload returnRentalPayload);
}
