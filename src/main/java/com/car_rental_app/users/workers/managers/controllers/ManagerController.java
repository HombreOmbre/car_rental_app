package com.car_rental_app.users.workers.managers.controllers;

import com.car_rental_app.users.workers.managers.dtos.ReportDto;
import com.car_rental_app.users.workers.managers.services.IManagerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/managers")
public class ManagerController {

    private final IManagerService managerService;

    public ManagerController(IManagerService managerService) {
        this.managerService = managerService;
    }

    @GetMapping("/{managerId}")
    public ResponseEntity<ReportDto> generateReport(
            @PathVariable Long managerId
    ) {
        return ResponseEntity.ok().body(managerService.generateReport(managerId));
    }
}
