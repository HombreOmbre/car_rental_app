package com.car_rental_app.rentals.services;

import com.car_rental_app.rentals.additionalFees.dtos.AdditionalFeeDto;
import com.car_rental_app.rentals.dtos.RentalDto;
import com.car_rental_app.rentals.dtos.TotalPriceWithAdditionalFeesDto;
import com.car_rental_app.rentals.additionalFees.payloads.AdditionalFeePayload;
import com.car_rental_app.rentals.payloads.RentalPayload;

public interface IRentalService {
    RentalDto makeRentalReservation(RentalPayload rentalPayload);
    TotalPriceWithAdditionalFeesDto getTotalPrice(Long rentalId);
    AdditionalFeeDto addAdditionalFeeToRental(Long rentalId, AdditionalFeePayload additionalFeePayload);
    void deleteAdditionalFee(Long rentalId, Long feeId);
}
