package com.erp.tax_management_api.service;

import com.erp.tax_management_api.dto.AuthResponse;
import com.erp.tax_management_api.dto.LoginRequest;
import com.erp.tax_management_api.dto.RegisterRequest;
import com.erp.tax_management_api.model.AppUser;
import com.erp.tax_management_api.model.Taxpayer;
import com.erp.tax_management_api.repository.AppUserRepository;
import com.erp.tax_management_api.repository.TaxpayerRepository;
import com.erp.tax_management_api.security.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuthService {

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private TaxpayerRepository taxpayerRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    /**
     * Registra un nuevo usuario vinculado a una empresa (Taxpayer).
     * @return El UUID del usuario recién creado.
     */
    public UUID registerUser(RegisterRequest request) {
        // 1. Validar existencia de la empresa
        Taxpayer taxpayer = taxpayerRepository.findById(request.getTaxpayerId())
                .orElseThrow(() -> new RuntimeException("Error: La empresa con ID " + request.getTaxpayerId() + " no existe."));

        // 2. Validar que el email no esté en uso
        if (appUserRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Lo sentimos, este correo electrónico ya se encuentra vinculado a una cuenta en Roraima Pay.");
        }

        // 3. Encriptar contraseña
        String hashedPassword = passwordEncoder.encode(request.getPassword());

        // 4. Mapear y guardar el usuario
        AppUser newUser = AppUser.builder()
                .taxpayer(taxpayer)
                .fullName(request.getFullName())
                .email(request.getEmail())
                .passwordHash(hashedPassword)
                .role("ROLE_USER")
                .isActive(true)
                .build();

        AppUser savedUser = appUserRepository.save(newUser);

        return savedUser.getId();
    }

    /**
     * Valida credenciales y genera un Token JWT.
     * @return Perfil completo del usuario y su token de acceso.
     */
    public AuthResponse loginUser(LoginRequest request) {
        // 1. Buscar usuario por email
        AppUser user = appUserRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Credenciales incorrectas: El usuario no existe."));

        // 2. Validar contraseña
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new RuntimeException("Credenciales incorrectas: La contraseña no coincide.");
        }

        // 3. Verificar si la cuenta está activa
        if (!user.getIsActive()) {
            throw new RuntimeException("Acceso denegado: Su cuenta está desactivada. Contacte al administrador.");
        }

        // 4. Generar Token JWT
        String token = jwtService.generateToken(user.getEmail(), user.getRole());

        // 5. Construir respuesta enriquecida
        return AuthResponse.builder()
                .token(token)
                .id(user.getId())
                .taxpayerId(user.getTaxpayer().getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .isActive(user.getIsActive())
                .build();
    }
}