package com.example.hotelapi.repo;

import com.example.hotelapi.entity.HotelRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HotelRoomRepository extends JpaRepository<HotelRoom, Long> {
    List<HotelRoom> findByHotel_Id(Long hotelId);
}
