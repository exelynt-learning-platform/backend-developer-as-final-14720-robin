package com.exelynt.booking.dto;

import com.exelynt.booking.enums.ReservationStatus;

import jakarta.validation.constraints.NotNull;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationUpdateRequest {

    @NotNull(message = "Reservation status is required")
    private ReservationStatus status;
}