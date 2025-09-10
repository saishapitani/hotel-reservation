// src/main/java/com/example/hotelapi/dto/ReservationCreateReq.java
package com.example.hotelapi.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class ReservationCreateReq {
    @NotNull(message = "hotelRoomId is required")
    private Long hotelRoomId;
    
    @NotNull(message = "checkIn is required")
    private LocalDate checkIn;
    
    @NotNull(message = "checkOut is required")
    private LocalDate checkOut;
    
    @Min(value = 1, message = "noOfGuests must be at least 1")
    private int noOfGuests;

    public Long getHotelRoomId() { return hotelRoomId; }
    public void setHotelRoomId(Long hotelRoomId) { this.hotelRoomId = hotelRoomId; }
    public LocalDate getCheckIn() { return checkIn; }
    public void setCheckIn(LocalDate checkIn) { this.checkIn = checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public void setCheckOut(LocalDate checkOut) { this.checkOut = checkOut; }
    public int getNoOfGuests() { return noOfGuests; }
    public void setNoOfGuests(int noOfGuests) { this.noOfGuests = noOfGuests; }
}
