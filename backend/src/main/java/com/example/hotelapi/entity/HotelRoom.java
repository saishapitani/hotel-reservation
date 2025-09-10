package com.example.hotelapi.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "hotel_room", uniqueConstraints = @UniqueConstraint(columnNames = {"hotel_id","room_type_id"}))
public class HotelRoom {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional=false) @JoinColumn(name="hotel_id")
    private Hotel hotel;

    @ManyToOne(optional=false) @JoinColumn(name="room_type_id")
    private RoomType roomType;

    @Column(name="base_price", nullable=false)
    private BigDecimal basePrice;

    @Column(name="total_rooms", nullable=false)
    private int totalRooms;

    public HotelRoom() {}

    public Long getId() { return id; }
    public Hotel getHotel() { return hotel; }
    public RoomType getRoomType() { return roomType; }
    public BigDecimal getBasePrice() { return basePrice; }
    public int getTotalRooms() { return totalRooms; }

    public void setId(Long id) { this.id = id; }
    public void setHotel(Hotel hotel) { this.hotel = hotel; }
    public void setRoomType(RoomType roomType) { this.roomType = roomType; }
    public void setBasePrice(BigDecimal basePrice) { this.basePrice = basePrice; }
    public void setTotalRooms(int totalRooms) { this.totalRooms = totalRooms; }
}
