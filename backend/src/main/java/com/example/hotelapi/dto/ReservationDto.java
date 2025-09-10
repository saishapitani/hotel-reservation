// dto/ReservationDto.java
package com.example.hotelapi.dto;
import java.time.LocalDate;
import java.util.UUID;
public record ReservationDto(
  UUID id, String hotelName, String roomTypeName, String status,
  LocalDate checkIn, LocalDate checkOut, int noOfGuests
) {}
