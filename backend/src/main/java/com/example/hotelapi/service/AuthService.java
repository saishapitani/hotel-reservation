package com.example.hotelapi.service;

import com.example.hotelapi.entity.AppUser;
import com.example.hotelapi.repo.AppUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {
    private final AppUserRepository repo;
    private final PasswordEncoder passwordEncoder;

    public AuthService(AppUserRepository repo, PasswordEncoder passwordEncoder) {
        this.repo = repo; this.passwordEncoder = passwordEncoder;
    }

    public AppUser signUp(String email, String rawPassword) {
        Optional<AppUser> exists = repo.findByEmail(email);
        if (exists.isPresent()) throw new IllegalStateException("Email already registered");
        AppUser u = new AppUser(email, passwordEncoder.encode(rawPassword), "USER");
        return repo.save(u);
    }

    public AppUser signIn(String email, String rawPassword) {
        AppUser u = repo.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("Invalid email/password"));
        if (!passwordEncoder.matches(rawPassword, u.getPassword())) {
            throw new IllegalArgumentException("Invalid email/password");
        }
        return u; // return user (frontend can store id/email); add JWT later if needed.
    }
}
