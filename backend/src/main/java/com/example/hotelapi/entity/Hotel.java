package com.example.hotelapi.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "hotel")
public class Hotel {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false) private String name;
    @Column(nullable=false) private String city;
    @Column(nullable=false) private String state;
    @Column(nullable=false) private String zipcode;

    public Hotel() {}
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getCity() { return city; }
    public String getState() { return state; }
    public String getZipcode() { return zipcode; }

    public void setId(Long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setCity(String city) { this.city = city; }
    public void setState(String state) { this.state = state; }
    public void setZipcode(String zipcode) { this.zipcode = zipcode; }
}
