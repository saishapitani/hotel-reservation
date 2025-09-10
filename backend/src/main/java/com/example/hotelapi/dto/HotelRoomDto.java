package com.example.hotelapi.dto;

import java.math.BigDecimal;
import java.util.UUID;
public record HotelRoomDto(UUID hotelRoomId, UUID hotelId, String roomType, BigDecimal price, int totalRooms) {}
