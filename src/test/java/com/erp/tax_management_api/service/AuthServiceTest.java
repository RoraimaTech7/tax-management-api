package com.erp.tax_management_api.service;

import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

import com.erp.tax_management_api.dto.AuthResponse;
import com.erp.tax_management_api.dto.LoginRequest;
import com.erp.tax_management_api.dto.RegisterRequest;
import com.erp.tax_management_api.model.AppUser;
import com.erp.tax_management_api.model.Taxpayer;
import com.erp.tax_management_api.repository.AppUserRepository;
import com.erp.tax_management_api.repository.TaxpayerRepository;
import com.erp.tax_management_api.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    private TaxpayerRepository taxpayerRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private AppUser user;
    private Taxpayer taxpayer;

    @BeforeEach
    void setUp() {
        taxpayer = Taxpayer.builder().id(UUID.randomUUID()).build();
        user = AppUser.builder()
                .id(UUID.randomUUID())
                .email("angel@roraimapay.com")
                .passwordHash("hashed_pass")
                .role("ROLE_USER")
                .taxpayer(taxpayer)
                .isActive(true)
                .build();
    }

    @Test
    @DisplayName("Registro exitoso: Debe guardar el usuario y devolver su ID")
    void registerUserSuccess() {
        RegisterRequest req = new RegisterRequest(taxpayer.getId(), "Angel Vargas", "nuevo@test.com", "123");

        when(taxpayerRepository.findById(any())).thenReturn(Optional.of(taxpayer));
        when(appUserRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(anyString())).thenReturn("hashed");
        when(appUserRepository.save(any())).thenReturn(user);

        UUID resultId = authService.registerUser(req);

        assertNotNull(resultId);
        verify(appUserRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("Login exitoso: Debe validar credenciales y devolver el Token")
    void loginUserSuccess() {
        LoginRequest req = new LoginRequest("angel@roraimapay.com", "password123");

        // GIVEN: El usuario existe y la contraseña coincide
        when(appUserRepository.findByEmail(req.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(eq("password123"), anyString())).thenReturn(true);

        // Ajuste para tu JwtService que pide (String, String)
        when(jwtService.generateToken(anyString(), anyString())).thenReturn("mocked-jwt-token");

        // WHEN
        AuthResponse response = authService.loginUser(req);

        // THEN
        assertNotNull(response);
        assertEquals("mocked-jwt-token", response.getToken());
        assertEquals("angel@roraimapay.com", response.getEmail());
        verify(jwtService).generateToken(user.getEmail(), user.getRole());
    }

    @Test
    @DisplayName("Login fallido: Debe lanzar excepción si la contraseña es errónea")
    void loginUserWrongPassword() {
        LoginRequest req = new LoginRequest("angel@roraimapay.com", "wrong_pass");

        when(appUserRepository.findByEmail(req.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(eq("wrong_pass"), anyString())).thenReturn(false);

        assertThrows(RuntimeException.class, () -> authService.loginUser(req));
    }
}