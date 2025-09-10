package com.example.hotelapi.config;

import com.example.hotelapi.entity.AppUser;
import com.example.hotelapi.repo.AppUserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component // <— this is what Spring was missing
public class JwtFilter extends OncePerRequestFilter {

  private final JwtUtil jwtUtil;
  private final AppUserRepository userRepo;

  public JwtFilter(JwtUtil jwtUtil, AppUserRepository userRepo) {
    this.jwtUtil = jwtUtil;
    this.userRepo = userRepo;
  }

  // JwtFilter.java
  @Override
  protected void doFilterInternal(HttpServletRequest request,
      HttpServletResponse response,
      FilterChain chain) throws ServletException, IOException {
    String authz = request.getHeader(HttpHeaders.AUTHORIZATION);
    if (authz == null || !authz.startsWith("Bearer ")) {
      chain.doFilter(request, response);
      return;
    }

    String token = authz.substring(7).trim();
    // minimal shape check: header.payload.signature (2 dots)
    if (token.isEmpty() || token.chars().filter(ch -> ch == '.').count() != 2) {
      // bad token => just continue WITHOUT authentication instead of throwing
      chain.doFilter(request, response);
      return;
    }

    String username = null;
    try {
      username = jwtUtil.extractUsername(token);
    } catch (Exception ignored) {
      // invalid token; proceed unauthenticated
      chain.doFilter(request, response);
      return;
    }

    if (username != null && SecurityContextHolder.getContext().getAuthentication() == null
        && jwtUtil.validate(token)) {

      var u = userRepo.findByEmail(username).orElse(null);
      if (u != null) {
        var principal = org.springframework.security.core.userdetails.User
            .withUsername(u.getEmail())
            .password(u.getPassword())
            .authorities("USER")
            .build();

        var auth = new UsernamePasswordAuthenticationToken(
            principal, null, principal.getAuthorities());
        auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(auth);
      }
    }

    chain.doFilter(request, response);
  }
}
