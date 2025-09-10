package com.example.hotelapi.controller;

import com.example.hotelapi.entity.Hotel;
import com.example.hotelapi.entity.HotelRoom;
import com.example.hotelapi.service.HotelService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hotels")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class HotelController {
    private final HotelService service;
    public HotelController(HotelService service){ this.service = service; }

    @GetMapping("/search")
    public List<Hotel> search(@RequestParam String zipcode) {
        return service.searchByZipcode(zipcode);
    }

    @GetMapping("/{hotelId}/rooms")
    public List<HotelRoom> rooms(@PathVariable Long hotelId) {
        return service.getRoomsForHotel(hotelId);
    }
}
