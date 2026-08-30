package com.exelynt.booking.repository;

import com.exelynt.booking.entity.Reservation;
import com.exelynt.booking.enums.ReservationStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface ReservationRepository
        extends JpaRepository<Reservation, Long> {

    /*
     * ============================================================
     * FETCH RESERVATION WITH RESOURCE + USER
     * ============================================================
     *
     * Resource and User are LAZY relationships in Reservation.
     *
     * EntityGraph ensures they are loaded together whenever
     * reservation data is returned to the service layer.
     */

    @Override
    @EntityGraph(attributePaths = {"resource", "user"})
    Page<Reservation> findAll(Pageable pageable);


    @Override
    @EntityGraph(attributePaths = {"resource", "user"})
    Optional<Reservation> findById(Long id);


    /*
     * ============================================================
     * USER FILTERING
     * ============================================================
     */

    @EntityGraph(attributePaths = {"resource", "user"})
    Page<Reservation> findByUserId(
            Long userId,
            Pageable pageable
    );


    @EntityGraph(attributePaths = {"resource", "user"})
    Page<Reservation> findByStatus(
            ReservationStatus status,
            Pageable pageable
    );


    @EntityGraph(attributePaths = {"resource", "user"})
    Page<Reservation> findByPriceGreaterThanEqual(
            BigDecimal minPrice,
            Pageable pageable
    );


    @EntityGraph(attributePaths = {"resource", "user"})
    Page<Reservation> findByPriceLessThanEqual(
            BigDecimal maxPrice,
            Pageable pageable
    );


    @EntityGraph(attributePaths = {"resource", "user"})
    Page<Reservation> findByStatusAndPriceGreaterThanEqual(
            ReservationStatus status,
            BigDecimal minPrice,
            Pageable pageable
    );


    @EntityGraph(attributePaths = {"resource", "user"})
    Page<Reservation> findByStatusAndPriceLessThanEqual(
            ReservationStatus status,
            BigDecimal maxPrice,
            Pageable pageable
    );


    @EntityGraph(attributePaths = {"resource", "user"})
    Page<Reservation> findByPriceBetween(
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Pageable pageable
    );


    @EntityGraph(attributePaths = {"resource", "user"})
    Page<Reservation> findByStatusAndPriceBetween(
            ReservationStatus status,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Pageable pageable
    );


    /*
     * ============================================================
     * USER + FILTERING
     * ============================================================
     */

    @EntityGraph(attributePaths = {"resource", "user"})
    Page<Reservation> findByUserIdAndStatus(
            Long userId,
            ReservationStatus status,
            Pageable pageable
    );


    @EntityGraph(attributePaths = {"resource", "user"})
    Page<Reservation> findByUserIdAndPriceGreaterThanEqual(
            Long userId,
            BigDecimal minPrice,
            Pageable pageable
    );


    @EntityGraph(attributePaths = {"resource", "user"})
    Page<Reservation> findByUserIdAndPriceLessThanEqual(
            Long userId,
            BigDecimal maxPrice,
            Pageable pageable
    );


    @EntityGraph(attributePaths = {"resource", "user"})
    Page<Reservation> findByUserIdAndPriceBetween(
            Long userId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Pageable pageable
    );


    @EntityGraph(attributePaths = {"resource", "user"})
    Page<Reservation> findByUserIdAndStatusAndPriceGreaterThanEqual(
            Long userId,
            ReservationStatus status,
            BigDecimal minPrice,
            Pageable pageable
    );


    @EntityGraph(attributePaths = {"resource", "user"})
    Page<Reservation> findByUserIdAndStatusAndPriceLessThanEqual(
            Long userId,
            ReservationStatus status,
            BigDecimal maxPrice,
            Pageable pageable
    );


    @EntityGraph(attributePaths = {"resource", "user"})
    Page<Reservation> findByUserIdAndStatusAndPriceBetween(
            Long userId,
            ReservationStatus status,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Pageable pageable
    );


    /*
     * ============================================================
     * OVERLAPPING RESERVATION CHECK
     * ============================================================
     *
     * Cancelled reservations are ignored.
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