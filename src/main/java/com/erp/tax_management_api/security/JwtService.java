package com.erp.tax_management_api.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

    // Esta es la firma de tu backend. Debe ser larga y secreta.
    private static final String SECRET = "FIRMA_SECRETA_MUY_LARGA_PARA_RORAIMA_PAY_2026_!@#$$%^&*";
    private final SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes());

    public String generateToken(String email, String role) {
        return Jwts.builder()
                .subject(email)                 // A quién le pertenece el token
                .claim("role", role)            // Qué permisos tiene
                .issuedAt(new Date())           // Fecha de creación
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 10)) // Expira en 10 horas
                .signWith(key)                  // Lo firmamos matemáticamente
                .compact();
    }
}