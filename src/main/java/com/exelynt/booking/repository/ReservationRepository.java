package com.exelynt.booking.repository;

import com.exelynt.booking.entity.Reservation;
import com.exelynt.booking.enums.ReservationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Repository
public interface ReservationRepository
        extends JpaRepository<Reservation, Long> {

    Page<Reservation> findByUserId(
            Long userId,
            Pageable pageable
    );


    Page<Reservation> findByStatus(
            ReservationStatus status,
            Pageable pageable
    );


    Page<Reservation> findByPriceGreaterThanEqual(
            BigDecimal minPrice,
            Pageable pageable
    );


    Page<Reservation> findByPriceLessThanEqual(
            BigDecimal maxPrice,
            Pageable pageable
    );


    Page<Reservation> findByStatusAndPriceGreaterThanEqual(
            ReservationStatus status,
            BigDecimal minPrice,
            Pageable pageable
    );


    Page<Reservation> findByStatusAndPriceLessThanEqual(
            ReservationStatus status,
            BigDecimal maxPrice,
            Pageable pageable
    );


    Page<Reservation> findByPriceBetween(
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Pageable pageable
    );


    Page<Reservation> findByStatusAndPriceBetween(
            ReservationStatus status,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Pageable pageable
    );

    Page<Reservation> findByUserIdAndStatus(
            Long userId,
            ReservationStatus status,
            Pageable pageable
    );

    Page<Reservation> findByUserIdAndPriceGreaterThanEqual(
            Long userId,
            BigDecimal minPrice,
            Pageable pageable
    );

    Page<Reservation> findByUserIdAndPriceLessThanEqual(
            Long userId,
            BigDecimal maxPrice,
            Pageable pageable
    );

    Page<Reservation> findByUserIdAndPriceBetween(
            Long userId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Pageable pageable
    );

    Page<Reservation> findByUserIdAndStatusAndPriceGreaterThanEqual(
            Long userId,
            ReservationStatus status,
            BigDecimal minPrice,
            Pageable pageable
    );

    Page<Reservation> findByUserIdAndStatusAndPriceLessThanEqual(
            Long userId,
            ReservationStatus status,
            BigDecimal maxPrice,
            Pageable pageable
    );

    Page<Reservation> findByUserIdAndStatusAndPriceBetween(
            Long userId,
            ReservationStatus status,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Pageable pageable
    );


    /*
     * Checks whether a resource already has an active
     * reservation overlapping the requested time.
     *
     * Existing:
     *     start < requestedEnd
     *
     * AND
     *
     *     end > requestedStart
     *
     * CANCELLED reservations are ignored.
     */
    @Query("""
            SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END
            FROM Reservation r
            WHERE r.resource.id = :resourceId
              AND r.status <> :cancelledStatus
              AND r.startTime < :requestedEnd
              AND r.endTime > :requestedStart
            """)
    boolean existsOverlappingReservation(
            @Param("resourceId") Long resourceId,
            @Param("requestedStart") LocalDateTime requestedStart,
            @Param("requestedEnd") LocalDateTime requestedEnd,
            @Param("cancelledStatus") ReservationStatus cancelledStatus
    );
}