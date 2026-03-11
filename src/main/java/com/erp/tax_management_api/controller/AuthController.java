package com.erp.tax_management_api.controller;

import com.erp.tax_management_api.dto.ApiResponse;
import com.erp.tax_management_api.dto.AuthResponse;
import com.erp.tax_management_api.dto.LoginRequest;
import com.erp.tax_management_api.dto.RegisterRequest;
import com.erp.tax_management_api.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación", description = "Gestión de acceso y registros")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Operation(summary = "Registrar usuario")
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UUID>> register(@RequestBody RegisterRequest request) {
        UUID userId = authService.registerUser(request);

        ApiResponse<UUID> response = ApiResponse.<UUID>builder()
                .success(true)
                .message("¡Usuario registrado con éxito!")
                .data(userId)
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Login de usuario")
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@RequestBody LoginRequest request) {
        AuthResponse authData = authService.loginUser(request);

        ApiResponse<AuthResponse> response = ApiResponse.<AuthResponse>builder()
                .success(true)
                .message("Autenticación exitosa")
                .data(authData)
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.ok(response);
    }
}