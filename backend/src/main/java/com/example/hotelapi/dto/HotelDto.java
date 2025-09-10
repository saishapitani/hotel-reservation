// dto/HotelDto.java
package com.example.hotelapi.dto;
import java.util.UUID;
public record HotelDto(UUID id, String name, String city, String state, String zipcode) {}
