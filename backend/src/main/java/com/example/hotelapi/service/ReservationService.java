// src/main/java/com/example/hotelapi/service/ReservationService.java
package com.example.hotelapi.service;

import com.example.hotelapi.dto.ReservationCreateReq;
import com.example.hotelapi.entity.AppUser;
import com.example.hotelapi.entity.Hotel;
import com.example.hotelapi.entity.HotelRoom;
import com.example.hotelapi.entity.Reservation;
import com.example.hotelapi.entity.RoomType;
import com.example.hotelapi.repo.AppUserRepository;
import com.example.hotelapi.repo.HotelRoomRepository;
import com.example.hotelapi.repo.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final AppUserRepository appUserRepository;
    private final HotelRoomRepository hotelRoomRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              AppUserRepository appUserRepository,
                              HotelRoomRepository hotelRoomRepository) {
        this.reservationRepository = reservationRepository;
        this.appUserRepository = appUserRepository;
        this.hotelRoomRepository = hotelRoomRepository;
    }

    @Transactional
    public Reservation createReservation(String userEmail, ReservationCreateReq req) {
        AppUser user = appUserRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userEmail));

        HotelRoom hr = hotelRoomRepository.findById(req.getHotelRoomId())
                .orElseThrow(() -> new IllegalArgumentException("HotelRoom not found: " + req.getHotelRoomId()));

        Hotel hotel = hr.getHotel();
        RoomType roomType = hr.getRoomType();
        BigDecimal pricePerNight = hr.getBasePrice();

        LocalDate in = req.getCheckIn();
        LocalDate out = req.getCheckOut();
        if (in == null || out == null || !out.isAfter(in)) {
            throw new IllegalArgumentException("Invalid check-in/check-out dates");
        }
        if (req.getNoOfGuests() <= 0) {
            throw new IllegalArgumentException("noOfGuests must be > 0");
        }

        // NOTE: add availability check here if desired (requires an overlap query in ReservationRepository)

        Reservation r = new Reservation();
        r.setUser(user);
        r.setHotel(hotel);
        r.setRoomType(roomType);
        r.setHotelRoom(hr);
        r.setStatus("CONFIRMED");
        r.setCheckIn(in);
        r.setCheckOut(out);
        r.setNoOfGuests(req.getNoOfGuests());
        r.setPricePerNight(pricePerNight);

        return reservationRepository.save(r);
    }

    @Transactional(readOnly = true)
    public List<Reservation> getMyReservations(String userEmail, String status) {
        AppUser user = appUserRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userEmail));
        // Repository method signature should be: List<Reservation> findByUserIdAndStatus(Long userId, String status);
        return reservationRepository.findByUserIdAndStatus(user.getId(), status);
    }

    @Transactional
    public void cancelReservation(String userEmail, Long reservationId) {
        AppUser user = appUserRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userEmail));

        Reservation r = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found: " + reservationId));

        if (!r.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Reservation does not belong to current user");
        }

        r.setStatus("CANCELED");
        reservationRepository.save(r);
    }
}
