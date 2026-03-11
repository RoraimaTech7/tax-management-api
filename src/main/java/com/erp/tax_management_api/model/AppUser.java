package com.erp.tax_management_api.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "APP_USERS", schema = "C##TAX_MANAGEMENT_DB")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "ID", columnDefinition = "RAW(16)", updatable = false, nullable = false)
    private UUID id;

    // --- MAGIA RELACIONAL ---
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "TAXPAYER_ID", nullable = false)
    private Taxpayer taxpayer;

    @Column(name = "FULL_NAME", length = 150)
    private String fullName;

    @Column(name = "EMAIL", nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "PASSWORD_HASH", nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "ROLE", length = 50)
    private String role;

    @Column(name = "IS_ACTIVE")
    private Boolean isActive;

    @CreationTimestamp
    @Column(name = "CREATED_AT", updatable = false)
    private LocalDateTime createdAt;
}