package com.exelynt.booking.dto;

import com.exelynt.booking.enums.ReservationStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationResponse {

    private Long id;

    private Long userId;
    private String username;

    private Long resourceId;
    private String resourceName;

    private LocalDateTime startTime;
    private LocalDateTime endTime;

    private BigDecimal price;

    private ReservationStatus status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}