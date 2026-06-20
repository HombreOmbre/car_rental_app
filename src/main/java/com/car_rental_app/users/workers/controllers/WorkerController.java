package com.car_rental_app.users.workers.controllers;

import com.car_rental_app.users.workers.dtos.EmployeeDto;
import com.car_rental_app.users.workers.dtos.ManagerDto;
import com.car_rental_app.users.workers.payloads.DemotePayload;
import com.car_rental_app.users.workers.payloads.PromotePayload;
import com.car_rental_app.users.workers.services.IWorkerService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/workers")
public class WorkerController {

    private final IWorkerService workerService;

    public WorkerController(IWorkerService workerService) {
        this.workerService = workerService;
    }

    @PutMapping("/employees")
    public ResponseEntity<ManagerDto> promoteEmployee(
            @RequestBody @Valid PromotePayload promotePayload
    ) {
        return ResponseEntity.ok().body(workerService.promoteEmployee(promotePayload));
    }

    @PutMapping("/managers")
    public ResponseEntity<EmployeeDto> demoteManager(
            @RequestBody @Valid DemotePayload demotePayload
    ) {
        return ResponseEntity.ok().body(workerService.demoteManager(demotePayload));
    }
}
