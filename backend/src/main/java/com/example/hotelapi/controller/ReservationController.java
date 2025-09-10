package com.example.hotelapi.controller;

import com.example.hotelapi.dto.ReservationCreateReq;
import com.example.hotelapi.entity.Reservation;
import com.example.hotelapi.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ReservationController {

    private final ReservationService service;

    public ReservationController(ReservationService service) {
        this.service = service;
    }

    // GET /api/me/reservations?status=ACTIVE|INACTIVE
    @GetMapping("/me/reservations")
    public ResponseEntity<?> myReservations(
            @AuthenticationPrincipal UserDetails user,
            @RequestParam String status
    ) {
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }
        List<?> list = service.getMyReservations(user.getUsername(), status);
        return ResponseEntity.ok(list);
    }

    // POST /api/me/reservations
    @PostMapping("/me/reservations")
    public ResponseEntity<?> create(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody ReservationCreateReq req
    ) {
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }
        Reservation saved = service.createReservation(user.getUsername(), req);
        return ResponseEntity.ok(saved);
    }

    // POST /api/me/reservations/{id}/cancel
    @PostMapping("/me/reservations/{id}/cancel")
    public ResponseEntity<?> cancel(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id
    ) {
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }
        service.cancelReservation(user.getUsername(), id);
        return ResponseEntity.ok(Map.of("ok", true));
    }
}
