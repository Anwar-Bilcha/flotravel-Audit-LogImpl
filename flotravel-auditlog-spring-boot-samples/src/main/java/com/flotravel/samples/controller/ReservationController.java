package com.flotravel.samples.controller;

import com.flotravel.auditlog.annotation.Auditable;
import com.flotravel.auditlog.model.AuditResource;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Sample controller demonstrating @Auditable annotation usage.
 */
@RestController
@RequestMapping("/api/reservations")
@Auditable(resourceEnum = AuditResource.RESERVATION)
public class ReservationController {

    private final List<Reservation> reservations = new ArrayList<>();

    @PostMapping
    @Auditable(action = "CREATE_RESERVATION", logRequestBody = true, logResponseBody = true)
    public ResponseEntity<Reservation> createReservation(@RequestBody CreateReservationRequest request) {
        Reservation reservation = new Reservation();
        reservation.setId(UUID.randomUUID().toString());
        reservation.setGuestName(request.getGuestName());
        reservation.setHotelName(request.getHotelName());
        reservation.setCheckIn(request.getCheckIn());
        reservation.setCheckOut(request.getCheckOut());
        reservation.setStatus("CONFIRMED");
        reservation.setCreatedAt(LocalDateTime.now());

        reservations.add(reservation);

        return ResponseEntity.status(HttpStatus.CREATED).body(reservation);
    }

    @GetMapping("/{id}")
    @Auditable(action = "GET_RESERVATION", logResponseBody = true)
    public ResponseEntity<Reservation> getReservation(@PathVariable String id) {
        return reservations.stream()
                .filter(r -> r.getId().equals(id))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    @Auditable(action = "LIST_RESERVATIONS", logResponseBody = false)
    public ResponseEntity<List<Reservation>> listReservations() {
        return ResponseEntity.ok(reservations);
    }

    @PutMapping("/{id}")
    @Auditable(action = "UPDATE_RESERVATION", logRequestBody = true, logResponseBody = true)
    public ResponseEntity<Reservation> updateReservation(
            @PathVariable String id,
            @RequestBody UpdateReservationRequest request
    ) {
        return reservations.stream()
                .filter(r -> r.getId().equals(id))
                .findFirst()
                .map(reservation -> {
                    if (request.getStatus() != null) {
                        reservation.setStatus(request.getStatus());
                    }
                    return ResponseEntity.ok(reservation);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Auditable(action = "DELETE_RESERVATION", logOnErrorOnly = false)
    public ResponseEntity<Void> deleteReservation(@PathVariable String id) {
        boolean removed = reservations.removeIf(r -> r.getId().equals(id));
        if (removed) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/{id}/cancel")
    @Auditable(action = "CANCEL_RESERVATION", logResponseBody = true)
    public ResponseEntity<Reservation> cancelReservation(@PathVariable String id) {
        return reservations.stream()
                .filter(r -> r.getId().equals(id))
                .findFirst()
                .map(reservation -> {
                    reservation.setStatus("CANCELLED");
                    return ResponseEntity.ok(reservation);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // DTOs
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateReservationRequest {
        private String guestName;
        private String hotelName;
        private LocalDateTime checkIn;
        private LocalDateTime checkOut;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateReservationRequest {
        private String status;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Reservation {
        private String id;
        private String guestName;
        private String hotelName;
        private LocalDateTime checkIn;
        private LocalDateTime checkOut;
        private String status;
        private LocalDateTime createdAt;
    }
}

