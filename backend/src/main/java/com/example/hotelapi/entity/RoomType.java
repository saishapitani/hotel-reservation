package com.example.hotelapi.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "room_type")
public class RoomType {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, unique=true) private String code;
    @Column(nullable=false, unique=true) private String name;

    public RoomType() {}
    public RoomType(String code, String name){ this.code=code; this.name=name; }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }

    public void setId(Long id) { this.id = id; }
    public void setCode(String code) { this.code = code; }
    public void setName(String name) { this.name = name; }
}
