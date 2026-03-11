package com.erp.tax_management_api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SettlementRequest {
    private UUID taxpayerId; // A qué empresa le vamos a cobrar
    private Integer fiscalYear; // De qué año es el impuesto (ej. 2024)
    private BigDecimal baseAmount; // Sobre cuánto dinero vamos a calcular el impuesto
}