package com.car_rental_app.users.workers.managers.services;

import com.car_rental_app.users.workers.managers.dtos.ReportDto;

public interface IManagerService {
    ReportDto generateReport(Long managerId);
}
