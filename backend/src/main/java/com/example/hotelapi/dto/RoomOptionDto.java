// dto/RoomOptionDto.java
package com.example.hotelapi.dto;
import java.math.BigDecimal;
import java.util.UUID;
public record RoomOptionDto(UUID id, String roomTypeCode, String roomTypeName,
                            BigDecimal basePrice, int totalRooms) {}
