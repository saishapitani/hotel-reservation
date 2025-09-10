package com.example.hotelapi.service;

import com.example.hotelapi.entity.Hotel;
import com.example.hotelapi.entity.HotelRoom;
import com.example.hotelapi.repo.HotelRepository;
import com.example.hotelapi.repo.HotelRoomRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HotelService {
    private final HotelRepository hotelRepository;
    private final HotelRoomRepository hotelRoomRepository;

    public HotelService(HotelRepository hotelRepository, HotelRoomRepository hotelRoomRepository) {
        this.hotelRepository = hotelRepository;
        this.hotelRoomRepository = hotelRoomRepository;
    }

    public List<Hotel> searchByZipcode(String zipcode) {
        return hotelRepository.findByZipcode(zipcode);
    }

    public List<HotelRoom> getRoomsForHotel(Long hotelId) {
        return hotelRoomRepository.findByHotel_Id(hotelId);
    }
}
