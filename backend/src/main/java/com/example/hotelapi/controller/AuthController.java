package com.example.hotelapi.controller;

import com.example.hotelapi.entity.AppUser;
import com.example.hotelapi.service.AuthService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class AuthController {
    private final AuthService service;
    public AuthController(AuthService service){ this.service = service; }

    @PostMapping("/register")
    public AppUser signup(@RequestBody Map<String,String> body) {
        return service.signUp(body.get("email"), body.get("password"));
    }

    @PostMapping("/login")
    public AppUser signin(@RequestBody Map<String,String> body) {
        return service.signIn(body.get("email"), body.get("password"));
    }
}
