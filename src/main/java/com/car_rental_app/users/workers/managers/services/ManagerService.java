package com.car_rental_app.users.workers.managers.services;

import com.car_rental_app.exceptions.ResourceNotFoundException;
import com.car_rental_app.rentalBranches.entities.RentalBranch;
import com.car_rental_app.users.workers.managers.dtos.ReportDto;
import com.car_rental_app.users.workers.managers.entities.Manager;
import com.car_rental_app.users.workers.managers.repositories.ManagerRepository;
import org.springframework.stereotype.Service;

@Service
public class ManagerService
    implements IManagerService {

    private final ManagerRepository managerRepository;

    public ManagerService(ManagerRepository managerRepository) {
        this.managerRepository = managerRepository;
    }

    @Override
    public ReportDto generateReport(Long managerId) {
        Manager manager = managerRepository
                .findById(managerId)
                .orElseThrow(() -> new ResourceNotFoundException("Manager not found: " + managerId));

        RentalBranch rentalBranch = manager.getRentalBranch();

        return ReportDto.builder()
                .branchCode(rentalBranch.getBranchCode())
                .workerCount(rentalBranch.getWorkers().size())
                .carCount(rentalBranch.getCars().size())
                .pickupCount(rentalBranch.getRentalPickups().size())
                .returnCount(rentalBranch.getRentalReturns().size())
                .build();
    }
}
