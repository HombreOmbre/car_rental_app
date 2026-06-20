package com.car_rental_app.users.workers.services;

import com.car_rental_app.users.workers.dtos.EmployeeDto;
import com.car_rental_app.users.workers.dtos.ManagerDto;
import com.car_rental_app.users.workers.payloads.DemotePayload;
import com.car_rental_app.users.workers.payloads.PromotePayload;

public interface IWorkerService {
    ManagerDto promoteEmployee(PromotePayload promotePayload);
    EmployeeDto demoteManager(DemotePayload demotePayload);
}
