package com.exelynt.booking.controller;

import com.exelynt.booking.dto.ReservationRequest;
import com.exelynt.booking.dto.ReservationResponse;
import com.exelynt.booking.dto.ReservationUpdateRequest;
import com.exelynt.booking.enums.ReservationStatus;
import com.exelynt.booking.service.ReservationService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
@Tag(
        name = "Reservations",
        description = "Reservation management APIs"
)
public class ReservationController {


    private final ReservationService reservationService;


    // ============================================================
    // CREATE RESERVATION
    // ============================================================

    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(
            @Valid @RequestBody ReservationRequest request
    ) {

        ReservationResponse response =
                reservationService.createReservation(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    // ============================================================
    // USER - GET OWN RESERVATIONS
    // ============================================================

    @GetMapping("/my")
    public ResponseEntity<Page<ReservationResponse>> getMyReservations(

            @RequestParam(required = false)
            ReservationStatus status,

            @RequestParam(required = false)
            BigDecimal minPrice,

            @RequestParam(required = false)
            BigDecimal maxPrice,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @RequestParam(defaultValue = "createdAt")
            String sortBy,

            @RequestParam(defaultValue = "desc")
            String direction
    ) {

        Pageable pageable =
                createPageable(
                        page,
                        size,
                        sortBy,
                        direction
                );

        return ResponseEntity.ok(
                reservationService.getMyReservations(
                        status,
                        minPrice,
                        maxPrice,
                        pageable
                )
        );
    }


    // ============================================================
    // USER - GET OWN RESERVATION BY ID
    // ============================================================

    @GetMapping("/my/{id}")
    public ResponseEntity<ReservationResponse> getMyReservationById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                reservationService.getMyReservationById(id)
        );
    }


    // ============================================================
    // ADMIN - GET ALL RESERVATIONS
    // ============================================================

    @GetMapping
    public ResponseEntity<Page<ReservationResponse>> getAllReservations(

            @RequestParam(required = false)
            ReservationStatus status,

            @RequestParam(required = false)
            BigDecimal minPrice,

            @RequestParam(required = false)
            BigDecimal maxPrice,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @RequestParam(defaultValue = "createdAt")
            String sortBy,

            @RequestParam(defaultValue = "desc")
            String direction
    ) {

        Pageable pageable =
                createPageable(
                        page,
                        size,
                        sortBy,
                        direction
                );

        return ResponseEntity.ok(
                reservationService.getAllReservations(
                        status,
                        minPrice,
                        maxPrice,
                        pageable
                )
        );
    }


    // ============================================================
    // ADMIN - GET RESERVATION BY ID
    // ============================================================

    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getReservationById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                reservationService.getReservationById(id)
        );
    }


    // ============================================================
    // ADMIN - UPDATE RESERVATION
    // ============================================================

    @PutMapping("/{id}")
    public ResponseEntity<ReservationResponse> updateReservation(

            @PathVariable Long id,

            @Valid
            @RequestBody
            ReservationUpdateRequest request
    ) {

        return ResponseEntity.ok(
                reservationService.updateReservation(
                        id,
                        request
                )
        );
    }


    // ============================================================
    // ADMIN - DELETE RESERVATION
    // ============================================================

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReservation(
            @PathVariable Long id
    ) {

        reservationService.deleteReservation(id);

        return ResponseEntity
                .noContent()
                .build();
    }


    // ============================================================
    // CREATE PAGEABLE
    // ============================================================

    private Pageable createPageable(
            int page,
            int size,
            String sortBy,
            String direction
    ) {

        if (page < 0) {
            page = 0;
        }

        if (size < 1 || size > 100) {
            size = 10;
        }

        Sort.Direction sortDirection =
                direction.equalsIgnoreCase("asc")
                        ? Sort.Direction.ASC
                        : Sort.Direction.DESC;

        return PageRequest.of(
                page,
                size,
                Sort.by(
                        sortDirection,
                        sortBy
                )
        );
    }
}