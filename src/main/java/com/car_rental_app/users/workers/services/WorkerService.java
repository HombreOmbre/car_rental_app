package com.car_rental_app.users.workers.services;

import com.car_rental_app.adresses.Address;
import com.car_rental_app.exceptions.ResourceNotFoundException;
import com.car_rental_app.rentalBranches.entities.RentalBranch;
import com.car_rental_app.rentalBranches.repositories.RentalBranchRepository;
import com.car_rental_app.users.workers.dtos.EmployeeDto;
import com.car_rental_app.users.workers.dtos.ManagerDto;
import com.car_rental_app.users.workers.employees.entities.Employee;
import com.car_rental_app.users.workers.entities.Worker;
import com.car_rental_app.users.workers.managers.entities.Manager;
import com.car_rental_app.users.workers.payloads.DemotePayload;
import com.car_rental_app.users.workers.payloads.PromotePayload;
import com.car_rental_app.users.workers.payloads.WorkerPayload;
import com.car_rental_app.users.workers.payloads.WorkerType;
import com.car_rental_app.users.workers.repositories.WorkerRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class WorkerService
    implements IWorkerService {

    private final WorkerRepository workerRepository;
    private final RentalBranchRepository rentalBranchRepository;

    public WorkerService(WorkerRepository workerRepository, RentalBranchRepository rentalBranchRepository) {
        this.workerRepository = workerRepository;
        this.rentalBranchRepository = rentalBranchRepository;
    }

    @Transactional
    @Override
    public ManagerDto promoteEmployee(PromotePayload promotePayload) {
        RentalBranch rentalBranch = rentalBranchRepository.
                findById(promotePayload.getRentalBranchId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Rental branch not found" + promotePayload.getRentalBranchId()));

        Employee employee = (Employee) rentalBranch.getWorkers().stream()
                .filter(worker ->
                    worker instanceof Employee &&
                    worker.getPesel().equalsIgnoreCase(promotePayload.getPesel()) &&
                    Objects.equals(worker.getId(), promotePayload.getEmployeeId()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Employee to promote not found"));

        Manager manager = Manager.builder()
                .firstName(employee.getFirstName())
                .secondName(employee.getSecondName())
                .lastName(employee.getLastName())
                .pesel(employee.getPesel())
                .birthDate(employee.getBirthDate())
                .address(employee.getAddress())
                .email(employee.getEmail())
                .phoneNumber(employee.getPhoneNumber())
                .hireDate(employee.getHireDate())
                .employmentType(employee.getEmploymentType())
                .salary(employee.getSalary())
                .rentalBranch(rentalBranch)
                .build();

        workerRepository.delete(employee);
        workerRepository.flush();

        return managerToManagerDto(workerRepository.save(manager));
    }

    @Override
    public EmployeeDto demoteManager(DemotePayload demotePayload) {
        RentalBranch rentalBranch = rentalBranchRepository.
                findById(demotePayload.getRentalBranchId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Rental branch not found" + demotePayload.getRentalBranchId()));

        Manager manager = (Manager) rentalBranch.getWorkers().stream()
                .filter(worker ->
                        worker instanceof Manager &&
                                worker.getPesel().equalsIgnoreCase(demotePayload.getPesel()) &&
                                Objects.equals(worker.getId(), demotePayload.getManagerId()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Manager to demote not found"));

        Employee employee = Employee.builder()
                .firstName(manager.getFirstName())
                .secondName(manager.getSecondName())
                .lastName(manager.getLastName())
                .pesel(manager.getPesel())
                .birthDate(manager.getBirthDate())
                .address(manager.getAddress())
                .email(manager.getEmail())
                .phoneNumber(manager.getPhoneNumber())
                .hireDate(manager.getHireDate())
                .employmentType(manager.getEmploymentType())
                .salary(manager.getSalary())
                .rentalBranch(rentalBranch)
                .performanceRating(demotePayload.getPerformanceRating())
                .build();

        workerRepository.delete(manager);
        workerRepository.flush();

        return employeeToEmployeeDto(workerRepository.save(employee));
    }

    public static Worker workerPayloadToWorker(WorkerPayload workerPayload) {
        return switch (workerPayload.getWorkerType()) {
            case WorkerType.EMPLOYEE -> {
                if (workerPayload.getPerformanceRating() == null) {
                    throw new IllegalArgumentException("Performance rating is required for Employee.");
                }

                if (workerPayload.getPerformanceRating() < 1 || workerPayload.getPerformanceRating() > 5) {
                    throw new IllegalArgumentException("Performance rating must be between 1 and 5.");
                }

                yield Employee.builder()
                        .firstName(workerPayload.getFirstName())
                        .secondName(workerPayload.getSecondName())
                        .lastName(workerPayload.getLastName())
                        .pesel(workerPayload.getPesel())
                        .birthDate(workerPayload.getBirthDate())
                        .address(Address.builder()
                                .city(workerPayload.getCity())
                                .street(workerPayload.getStreet())
                                .zipCode(workerPayload.getZipCode())
                                .buildingNumber(workerPayload.getBuildingNumber())
                                .flatNumber(workerPayload.getFlatNumber())
                                .build())
                        .email(workerPayload.getEmail())
                        .phoneNumber(workerPayload.getPhoneNumber())
                        .hireDate(workerPayload.getHireDate())
                        .salary(workerPayload.getSalary())
                        .performanceRating(workerPayload.getPerformanceRating())
                        .build();
            }

            case WorkerType.MANAGER -> Manager.builder()
                    .firstName(workerPayload.getFirstName())
                    .secondName(workerPayload.getSecondName())
                    .lastName(workerPayload.getLastName())
                    .pesel(workerPayload.getPesel())
                    .birthDate(workerPayload.getBirthDate())
                    .address(Address.builder()
                            .city(workerPayload.getCity())
                            .street(workerPayload.getStreet())
                            .zipCode(workerPayload.getZipCode())
                            .buildingNumber(workerPayload.getBuildingNumber())
                            .flatNumber(workerPayload.getFlatNumber())
                            .build())
                    .email(workerPayload.getEmail())
                    .phoneNumber(workerPayload.getPhoneNumber())
                    .hireDate(workerPayload.getHireDate())
                    .salary(workerPayload.getSalary())
                    .build();
        };
    }

    private ManagerDto managerToManagerDto(Manager manager) {
        return ManagerDto.builder()
                .id(manager.getId())
                .firstName(manager.getFirstName())
                .secondName(manager.getSecondName())
                .lastName(manager.getLastName())
                .pesel(manager.getPesel())
                .birthDate(manager.getBirthDate())
                .city(manager.getAddress().getCity())
                .street(manager.getAddress().getStreet())
                .zipCode(manager.getAddress().getZipCode())
                .buildingNumber(manager.getAddress().getBuildingNumber())
                .flatNumber(manager.getAddress().getFlatNumber())
                .email(manager.getEmail())
                .phoneNumber(manager.getPhoneNumber())
                .hireDate(manager.getHireDate())
                .employmentType(manager.getEmploymentType())
                .salary(manager.calculateSalary())
                .build();
    }

    private EmployeeDto employeeToEmployeeDto(Employee employee) {
        return EmployeeDto.builder()
                .id(employee.getId())
                .firstName(employee.getFirstName())
                .secondName(employee.getSecondName())
                .lastName(employee.getLastName())
                .pesel(employee.getPesel())
                .birthDate(employee.getBirthDate())
                .city(employee.getAddress().getCity())
                .street(employee.getAddress().getStreet())
                .zipCode(employee.getAddress().getZipCode())
                .buildingNumber(employee.getAddress().getBuildingNumber())
                .flatNumber(employee.getAddress().getFlatNumber())
                .email(employee.getEmail())
                .phoneNumber(employee.getPhoneNumber())
                .hireDate(employee.getHireDate())
                .employmentType(employee.getEmploymentType())
                .salary(employee.calculateSalary())
                .performanceRating(employee.getPerformanceRating())
                .build();
    }
}
