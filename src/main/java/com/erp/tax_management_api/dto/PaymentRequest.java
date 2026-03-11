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
public class PaymentRequest {
    private UUID settlementId; // A qué liquidación le estamos abonando
    private BigDecimal amountPaid; // Cuánto están pagando
    private String paymentMethod; // Cómo están pagando (Transferencia, Efectivo...)
    private String referenceCode; // El número de comprobante del banco
}