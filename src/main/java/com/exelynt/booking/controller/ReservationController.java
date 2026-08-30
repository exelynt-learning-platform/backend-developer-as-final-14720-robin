package com.exelynt.booking.controller;

import com.exelynt.booking.dto.ReservationRequest;
import com.exelynt.booking.dto.ReservationResponse;
import com.exelynt.booking.dto.ReservationUpdateRequest;
import com.exelynt.booking.enums.ReservationStatus;
import com.exelynt.booking.service.ReservationService;
import com.exelynt.booking.util.PageableUtil;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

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

    @Operation(
            summary = "Create reservation",
            description = "Create a reservation for the authenticated user"
    )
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

    @Operation(
            summary = "Get my reservations",
            description = "Get reservations belonging to the authenticated user"
    )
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
                PageableUtil.createPageable(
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

    @Operation(
            summary = "Get my reservation by ID"
    )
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

    @Operation(
            summary = "Get all reservations",
            description = "ADMIN only. Supports filtering, pagination and sorting"
    )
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
                PageableUtil.createPageable(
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

    @Operation(
            summary = "Get reservation by ID",
            description = "ADMIN only"
    )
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

    @Operation(
            summary = "Update reservation status",
            description = "ADMIN only"
    )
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

    @Operation(
            summary = "Delete reservation",
            description = "ADMIN only"
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReservation(
            @PathVariable Long id
    ) {

        reservationService.deleteReservation(id);

        return ResponseEntity
                .noContent()
                .build();
    }
}