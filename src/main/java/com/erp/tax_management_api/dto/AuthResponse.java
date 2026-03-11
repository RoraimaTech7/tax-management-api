package com.erp.tax_management_api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponse {
    private String token;
    private String type; // Siempre será "Bearer"

    private UUID id;          // ID del Usuario (AppUser)
    private UUID taxpayerId;  // ID de la Empresa (Taxpayer)

    private String fullName;
    private String email;
    private String role;
    private Boolean isActive;
    private LocalDateTime createdAt;
}