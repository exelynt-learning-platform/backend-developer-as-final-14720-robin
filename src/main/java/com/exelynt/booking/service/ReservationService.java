package com.exelynt.booking.service;

import com.exelynt.booking.dto.ReservationRequest;
import com.exelynt.booking.dto.ReservationResponse;
import com.exelynt.booking.dto.ReservationUpdateRequest;

import com.exelynt.booking.entity.Reservation;
import com.exelynt.booking.entity.Resource;
import com.exelynt.booking.entity.User;

import com.exelynt.booking.enums.ReservationStatus;

import com.exelynt.booking.exception.BadRequestException;
import com.exelynt.booking.exception.ReservationConflictException;
import com.exelynt.booking.exception.ReservationNotFoundException;
import com.exelynt.booking.exception.ResourceNotFoundException;

import com.exelynt.booking.repository.ReservationRepository;
import com.exelynt.booking.repository.ResourceRepository;
import com.exelynt.booking.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class ReservationService {


    private final ReservationRepository reservationRepository;

    private final ResourceRepository resourceRepository;

    private final UserRepository userRepository;


    // ============================================================
    // CREATE RESERVATION
    // ============================================================

    public ReservationResponse createReservation(
            ReservationRequest request
    ) {

        validateTimeRange(
                request.getStartTime(),
                request.getEndTime()
        );


        /*
         * User identity comes ONLY from JWT.
         */
        String username =
                getAuthenticatedUsername();


        User user =
                getUserByUsername(username);


        Resource resource =
                resourceRepository
                        .findById(request.getResourceId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Resource not found with id: "
                                                + request.getResourceId()
                                )
                        );


        if (!resource.isAvailable()) {

            throw new BadRequestException(
                    "Resource is currently unavailable"
            );
        }


        boolean overlapping =
                reservationRepository
                        .existsOverlappingReservation(
                                resource.getId(),
                                request.getStartTime(),
                                request.getEndTime(),
                                ReservationStatus.CANCELLED
                        );


        if (overlapping) {

            throw new ReservationConflictException(
                    "Resource is already booked for the requested time"
            );
        }


        BigDecimal price =
                calculatePrice(
                        resource.getPricePerHour(),
                        request.getStartTime(),
                        request.getEndTime()
                );


        Reservation reservation =
                Reservation.builder()
                        .resource(resource)
                        .user(user)
                        .startTime(request.getStartTime())
                        .endTime(request.getEndTime())
                        .price(price)
                        .status(ReservationStatus.PENDING)
                        .build();


        Reservation savedReservation =
                reservationRepository.save(reservation);


        return mapToResponse(savedReservation);
    }


    // ============================================================
    // USER - GET OWN RESERVATIONS
    // ============================================================

    @Transactional(readOnly = true)
    public Page<ReservationResponse> getMyReservations(
            Pageable pageable
    ) {

        String username =
                getAuthenticatedUsername();

        User user =
                getUserByUsername(username);


        return reservationRepository
                .findByUserId(
                        user.getId(),
                        pageable
                )
                .map(this::mapToResponse);
    }


    // ============================================================
    // USER - GET OWN RESERVATIONS WITH FILTERS
    // ============================================================

    @Transactional(readOnly = true)
    public Page<ReservationResponse> getMyReservations(
            ReservationStatus status,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Pageable pageable
    ) {

        validatePriceRange(
                minPrice,
                maxPrice
        );


        String username =
                getAuthenticatedUsername();


        User user =
                getUserByUsername(username);


        Long userId = user.getId();


        Page<Reservation> reservations;


        if (status != null
                && minPrice != null
                && maxPrice != null) {

            reservations =
                    reservationRepository
                            .findByUserIdAndStatusAndPriceBetween(
                                    userId,
                                    status,
                                    minPrice,
                                    maxPrice,
                                    pageable
                            );

        } else if (status != null
                && minPrice != null) {

            reservations =
                    reservationRepository
                            .findByUserIdAndStatusAndPriceGreaterThanEqual(
                                    userId,
                                    status,
                                    minPrice,
                                    pageable
                            );

        } else if (status != null
                && maxPrice != null) {

            reservations =
                    reservationRepository
                            .findByUserIdAndStatusAndPriceLessThanEqual(
                                    userId,
                                    status,
                                    maxPrice,
                                    pageable
                            );

        } else if (minPrice != null
                && maxPrice != null) {

            reservations =
                    reservationRepository
                            .findByUserIdAndPriceBetween(
                                    userId,
                                    minPrice,
                                    maxPrice,
                                    pageable
                            );

        } else if (status != null) {

            reservations =
                    reservationRepository
                            .findByUserIdAndStatus(
                                    userId,
                                    status,
                                    pageable
                            );

        } else if (minPrice != null) {

            reservations =
                    reservationRepository
                            .findByUserIdAndPriceGreaterThanEqual(
                                    userId,
                                    minPrice,
                                    pageable
                            );

        } else if (maxPrice != null) {

            reservations =
                    reservationRepository
                            .findByUserIdAndPriceLessThanEqual(
                                    userId,
                                    maxPrice,
                                    pageable
                            );

        } else {

            reservations =
                    reservationRepository
                            .findByUserId(
                                    userId,
                                    pageable
                            );
        }


        return reservations.map(
                this::mapToResponse
        );
    }


    // ============================================================
    // USER - GET OWN RESERVATION BY ID
    // ============================================================

    @Transactional(readOnly = true)
    public ReservationResponse getMyReservationById(
            Long id
    ) {

        Reservation reservation =
                findReservation(id);


        String username =
                getAuthenticatedUsername();


        if (!reservation.getUser()
                .getUsername()
                .equals(username)) {

            throw new ReservationNotFoundException(
                    "Reservation not found with id: " + id
            );
        }


        return mapToResponse(reservation);
    }


    // ============================================================
    // ADMIN - GET ALL RESERVATIONS
    // ============================================================

    @Transactional(readOnly = true)
    public Page<ReservationResponse> getAllReservations(
            Pageable pageable
    ) {

        return reservationRepository
                .findAll(pageable)
                .map(this::mapToResponse);
    }


    // ============================================================
    // ADMIN - GET ALL RESERVATIONS WITH FILTERS
    // ============================================================

    @Transactional(readOnly = true)
    public Page<ReservationResponse> getAllReservations(
            ReservationStatus status,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Pageable pageable
    ) {

        validatePriceRange(
                minPrice,
                maxPrice
        );


        Page<Reservation> reservations;


        if (status != null
                && minPrice != null
                && maxPrice != null) {

            reservations =
                    reservationRepository
                            .findByStatusAndPriceBetween(
                                    status,
                                    minPrice,
                                    maxPrice,
                                    pageable
                            );

        } else if (status != null
                && minPrice != null) {

            reservations =
                    reservationRepository
                            .findByStatusAndPriceGreaterThanEqual(
                                    status,
                                    minPrice,
                                    pageable
                            );

        } else if (status != null
                && maxPrice != null) {

            reservations =
                    reservationRepository
                            .findByStatusAndPriceLessThanEqual(
                                    status,
                                    maxPrice,
                                    pageable
                            );

        } else if (minPrice != null
                && maxPrice != null) {

            reservations =
                    reservationRepository
                            .findByPriceBetween(
                                    minPrice,
                                    maxPrice,
                                    pageable
                            );

        } else if (status != null) {

            reservations =
                    reservationRepository
                            .findByStatus(
                                    status,
                                    pageable
                            );

        } else if (minPrice != null) {

            reservations =
                    reservationRepository
                            .findByPriceGreaterThanEqual(
                                    minPrice,
                                    pageable
                            );

        } else if (maxPrice != null) {

            reservations =
                    reservationRepository
                            .findByPriceLessThanEqual(
                                    maxPrice,
                                    pageable
                            );

        } else {

            reservations =
                    reservationRepository
                            .findAll(pageable);
        }


        return reservations.map(
                this::mapToResponse
        );
    }


    // ============================================================
    // ADMIN - GET RESERVATION BY ID
    // ============================================================

    @Transactional(readOnly = true)
    public ReservationResponse getReservationById(
            Long id
    ) {

        return mapToResponse(
                findReservation(id)
        );
    }


    // ============================================================
    // ADMIN - UPDATE RESERVATION
    // ============================================================

    public ReservationResponse updateReservation(
            Long id,
            ReservationUpdateRequest request
    ) {

        if (request.getStatus() == null) {

            throw new BadRequestException(
                    "Reservation status is required"
            );
        }


        Reservation reservation =
                findReservation(id);


        reservation.setStatus(
                request.getStatus()
        );


        return mapToResponse(
                reservationRepository.save(
                        reservation
                )
        );
    }


    // ============================================================
    // ADMIN - DELETE RESERVATION
    // ============================================================

    public void deleteReservation(Long id) {

        Reservation reservation =
                findReservation(id);

        reservationRepository.delete(
                reservation
        );
    }


    // ============================================================
    // FIND RESERVATION
    // ============================================================

    private Reservation findReservation(
            Long id
    ) {

        return reservationRepository
                .findById(id)
                .orElseThrow(() ->
                        new ReservationNotFoundException(
                                "Reservation not found with id: "
                                        + id
                        )
                );
    }


    // ============================================================
    // FIND USER
    // ============================================================

    private User getUserByUsername(
            String username
    ) {

        return userRepository
                .findByUsername(username)
                .orElseThrow(() ->
                        new BadRequestException(
                                "Authenticated user not found"
                        )
                );
    }


    // ============================================================
    // VALIDATE TIME RANGE
    // ============================================================

    private void validateTimeRange(
            LocalDateTime startTime,
            LocalDateTime endTime
    ) {

        if (startTime == null
                || endTime == null) {

            throw new BadRequestException(
                    "Start time and end time are required"
            );
        }


        if (!startTime.isBefore(endTime)) {

            throw new BadRequestException(
                    "Start time must be before end time"
            );
        }
    }


    // ============================================================
    // VALIDATE PRICE RANGE
    // ============================================================

    private void validatePriceRange(
            BigDecimal minPrice,
            BigDecimal maxPrice
    ) {

        if (minPrice != null
                && minPrice.compareTo(
                BigDecimal.ZERO
        ) < 0) {

            throw new BadRequestException(
                    "Minimum price cannot be negative"
            );
        }


        if (maxPrice != null
                && maxPrice.compareTo(
                BigDecimal.ZERO
        ) < 0) {

            throw new BadRequestException(
                    "Maximum price cannot be negative"
            );
        }


        if (minPrice != null
                && maxPrice != null
                && minPrice.compareTo(maxPrice) > 0) {

            throw new BadRequestException(
                    "Minimum price cannot be greater than maximum price"
            );
        }
    }


    // ============================================================
    // CALCULATE PRICE
    // ============================================================

    private BigDecimal calculatePrice(
            BigDecimal pricePerHour,
            LocalDateTime startTime,
            LocalDateTime endTime
    ) {

        if (pricePerHour == null
                || pricePerHour.compareTo(
                BigDecimal.ZERO
        ) < 0) {

            throw new BadRequestException(
                    "Resource price per hour must be valid"
            );
        }


        long minutes =
                Duration.between(
                        startTime,
                        endTime
                ).toMinutes();


        BigDecimal durationInHours =
                BigDecimal.valueOf(minutes)
                        .divide(
                                BigDecimal.valueOf(60),
                                4,
                                RoundingMode.HALF_UP
                        );


        return pricePerHour
                .multiply(durationInHours)
                .setScale(
                        2,
                        RoundingMode.HALF_UP
                );
    }


    // ============================================================
    // GET AUTHENTICATED USERNAME
    // ============================================================

    private String getAuthenticatedUsername() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();


        if (authentication == null
                || !authentication.isAuthenticated()) {

            throw new BadRequestException(
                    "Authenticated user is required"
            );
        }


        return authentication.getName();
    }


    // ============================================================
    // ENTITY -> RESPONSE DTO
    // ============================================================

    private ReservationResponse mapToResponse(
            Reservation reservation
    ) {

        /*
         * Resource and User are guaranteed to be initialized
         * by ReservationRepository's @EntityGraph.
         */

        return ReservationResponse.builder()

                .id(reservation.getId())

                .resourceId(
                        reservation.getResource().getId()
                )

                .resourceName(
                        reservation.getResource().getName()
                )

                .userId(
                        reservation.getUser().getId()
                )

                .username(
                        reservation.getUser().getUsername()
                )

                .startTime(
                        reservation.getStartTime()
                )

                .endTime(
                        reservation.getEndTime()
                )

                .price(
                        reservation.getPrice()
                )

                .status(
                        reservation.getStatus()
                )

                .build();
    }
}