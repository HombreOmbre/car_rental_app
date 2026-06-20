package com.car_rental_app.users.workers.managers.dtos;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ReportDto {
    private String branchCode;
    private int workerCount;
    private int carCount;
    private int pickupCount;
    private int returnCount;
}
