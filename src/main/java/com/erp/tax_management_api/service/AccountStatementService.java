package com.erp.tax_management_api.service;

import com.erp.tax_management_api.dto.AccountStatement;
import com.erp.tax_management_api.model.Taxpayer;
import com.erp.tax_management_api.model.Settlement;
import com.erp.tax_management_api.model.Payment;
import com.erp.tax_management_api.repository.TaxpayerRepository;
import com.erp.tax_management_api.repository.SettlementRepository;
import com.erp.tax_management_api.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AccountStatementService {

    @Autowired
    private TaxpayerRepository taxpayerRepository;

    @Autowired
    private SettlementRepository settlementRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    public AccountStatement getConsolidatedStatement(UUID taxpayerId) {
        Taxpayer taxpayer = taxpayerRepository.findById(taxpayerId)
                .orElseThrow(() -> new RuntimeException("Taxpayer not found: " + taxpayerId));

        // 1. Obtener liquidaciones pendientes
        List<Settlement> pending = settlementRepository.findByTaxpayerIdAndStatus(taxpayerId, "PENDING");

        // 2. Obtener pagos (Usando el repositorio que definiremos abajo)
        List<Payment> payments = paymentRepository.findBySettlementTaxpayerId(taxpayerId);

        // 3. Calcular saldo total
        BigDecimal total = pending.stream()
                .map(Settlement::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 4. Mapeo explícito al DTO AccountStatement
        return AccountStatement.builder()
                .taxpayerName(taxpayer.getFullName())
                .taxId(taxpayer.getTaxId())
                .totalBalance(total)
                .pendingSettlements(pending.stream()
                        .map(s -> AccountStatement.SettlementDetail.builder()
                                .id(s.getId())
                                .fiscalYear(s.getFiscalYear())
                                .amount(s.getTotalAmount())
                                .status(s.getStatus())
                                .build())
                        .collect(Collectors.toList()))
                .paymentHistory(payments.stream()
                        .map(p -> AccountStatement.PaymentDetail.builder()
                                .id(p.getId())
                                .amountPaid(p.getAmountPaid()) // Usamos tu campo exacto
                                .paymentDate(p.getPaymentDate() != null ? p.getPaymentDate().toString() : "N/A")
                                .settlementId(p.getSettlement() != null ? p.getSettlement().getId().toString() : "")
                                .build())
                        .collect(Collectors.toList()))
                .build();
    }
}