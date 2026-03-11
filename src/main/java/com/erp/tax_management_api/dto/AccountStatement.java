package com.erp.tax_management_api.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountStatement {
    private String taxpayerName;
    private String taxId;
    private BigDecimal totalBalance;
    private List<SettlementDetail> pendingSettlements;
    private List<PaymentDetail> paymentHistory;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SettlementDetail {
        private UUID id;
        private Integer fiscalYear;
        private BigDecimal amount;
        private String status;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaymentDetail {
        private UUID id;
        private BigDecimal amountPaid;
        private String paymentDate;
        private String settlementId;
    }
}