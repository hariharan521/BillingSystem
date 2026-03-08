package com.example.BillingSystem.Util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

@Service
public class JwtService {
    private static final String SECRET_STRING = "my-very-strong-secret-key-32chars!";
    private final SecretKey key = Keys.hmacShaKeyFor(SECRET_STRING.getBytes(StandardCharsets.UTF_8));

    // Generate token with email and role
    public String generateToken(String email, String role){
        return Jwts.builder()
                .setSubject(email)          // <-- email goes here
                .claim("role", role)        // <-- role goes here
                .signWith(key)
                .compact();
    }

    // Extract role from token
    public String extractRole(String token){
        return extractAllClaims(token).get("role", String.class);
    }

    // Extract email from token
    public String extractEmail(String token){
        return extractAllClaims(token).getSubject();   // <-- CORRECT
    }

    // Parse token claims
    private Claims extractAllClaims(String token){
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}