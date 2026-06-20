package com.car_rental_app.users.workers.employees.services;

import com.car_rental_app.exceptions.ResourceNotFoundException;
import com.car_rental_app.rentals.additionalFees.entities.AdditionalFee;
import com.car_rental_app.rentals.dtos.RentalDto;
import com.car_rental_app.rentals.entities.Rental;
import com.car_rental_app.rentals.entities.RentalStatus;
import com.car_rental_app.rentals.services.RentalService;
import com.car_rental_app.users.workers.employees.entities.Employee;
import com.car_rental_app.users.workers.employees.payloads.PickupRentalPayload;
import com.car_rental_app.users.workers.employees.payloads.ReturnRentalPayload;
import com.car_rental_app.users.workers.employees.repository.EmployeeRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class EmployeeService
    implements IEmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Transactional
    @Override
    public RentalDto processPickup(Long employeeId, PickupRentalPayload processRentalPayload) {
        validateRentalStatusForProcessPickup(processRentalPayload.getStatus());
        Employee employee = validateEmployee(employeeId);
        validateEmployeeWorksInBranch(employee, processRentalPayload.getBranchCode());

        Rental rental = validateIfRentalExists(employee, processRentalPayload.getRentalId());
        validateIfRentalStatusIsNotCancelled(rental);

        employee.processPickup(rental, processRentalPayload.getStatus());

        return RentalService.rentalToRentalDto(rental);
    }

    @Transactional
    @Override
    public RentalDto processReturn(Long employeeId, ReturnRentalPayload returnRentalPayload) {
        validateRentalStatusForProcessReturn(returnRentalPayload.getStatus());
        Employee employee = validateEmployee(employeeId);
        validateEmployeeWorksInBranch(employee, returnRentalPayload.getBranchCode());

        Rental rental = validateIfRentalExists(employee, returnRentalPayload.getRentalId());
        validateIfRentalStatusIsNotCancelled(rental);

        employee.processReturn(
                rental,
                returnRentalPayload.getStatus(),
                returnRentalPayload.getCarStatus(),
                returnRentalPayload.getFees().stream()
                        .map(fee -> AdditionalFee.builder()
                                .feeType(fee.getFeeType())
                                .description(fee.getDescription())
                                .amount(fee.getAmount())
                                .build()
                        ).toList()
        );


        return RentalService.rentalToRentalDto(rental);
    }

    public Employee validateEmployee(Long employeeId) {
        return employeeRepository
                .findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + employeeId));
    }

    private void validateIfRentalStatusIsNotCancelled(Rental rental) {
        if (rental.getStatus() == RentalStatus.CANCELLED) {
            throw new IllegalArgumentException("Rental is already cancelled.");
        }
    }

    private void validateEmployeeWorksInBranch(Employee employee, String branchCode) {
        if (!employee.getRentalBranch().getBranchCode().equalsIgnoreCase(branchCode)) {
            throw new IllegalArgumentException("Wrong branch code.");
        }
    }

    private Rental validateIfRentalExists(Employee employee, Long rentalId) {
        return employee
                .getRentalBranch()
                .getRentalPickups().stream()
                    .filter(rent -> Objects.equals(rent.getId(), rentalId))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException(
                            "There is no such rental (" + rentalId + ") in rental branch")
                    );
    }

    private void validateRentalStatusForProcessPickup(RentalStatus rentalStatus) {
        if (rentalStatus != RentalStatus.ACTIVE && rentalStatus != RentalStatus.CANCELLED) {
            throw new IllegalArgumentException("Wrong rental status for processing pickup.");
        }
    }

    private void validateRentalStatusForProcessReturn(RentalStatus rentalStatus) {
        if (rentalStatus != RentalStatus.COMPLETED) {
            throw new IllegalArgumentException("Wrong rental status for processing return.");
        }
    }
}
