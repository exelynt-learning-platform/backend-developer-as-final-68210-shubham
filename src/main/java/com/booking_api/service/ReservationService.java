package com.booking_api.service;

import com.booking_api.dto.ReservationRequest;
import com.booking_api.dto.ReservationResponse;
import com.booking_api.dto.ReservationStatusUpdateRequest;
import com.booking_api.entity.ReservationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;

public interface ReservationService {
    ReservationResponse createReservation(ReservationRequest request);
    Page<ReservationResponse> getReservations(
            ReservationStatus status,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Pageable pageable
    );
    ReservationResponse getReservationById(Long id);
    ReservationResponse updateReservationStatus(Long id, ReservationStatusUpdateRequest request);
    void deleteReservation(Long id);

}
