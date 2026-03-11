package com.erp.tax_management_api.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "SETTLEMENTS") // Debe coincidir exactamente con la tabla de Oracle
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Settlement {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Relación: Muchas liquidaciones pueden pertenecer a un solo contribuyente
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "taxpayer_id", nullable = false)
    private Taxpayer taxpayer;

    @Column(name = "fiscal_year", nullable = false)
    private Integer fiscalYear;

    // BigDecimal para que los cálculos de dinero sean exactos
    @Column(name = "base_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal baseAmount;

    @Column(name = "interest_amount", precision = 19, scale = 2)
    private BigDecimal interestAmount;

    @Column(name = "total_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalAmount;

    @Column(nullable = false, length = 20)
    private String status;

    // updatable = false asegura que Spring Boot no intente modificar esta fecha
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;
}