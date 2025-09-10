// src/main/java/com/example/hotelapi/repo/ReservationRepository.java
package com.example.hotelapi.repo;

import com.example.hotelapi.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    // matches ReservationService.getMyReservations(...)
    List<Reservation> findByUserIdAndStatus(Long userId, String status);
}
