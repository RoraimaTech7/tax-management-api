package com.erp.tax_management_api.service;

import com.erp.tax_management_api.dto.PaymentRequest;
import com.erp.tax_management_api.model.Payment;
import com.erp.tax_management_api.model.Settlement;
import com.erp.tax_management_api.repository.PaymentRepository;
import com.erp.tax_management_api.repository.SettlementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private SettlementRepository settlementRepository;

    @Transactional
    public String processPayment(PaymentRequest request) {
        Settlement settlement = settlementRepository.findById(request.getSettlementId())
                .orElseThrow(() -> new RuntimeException("Settlement not found"));

        if ("PAID".equals(settlement.getStatus())) return "ERROR: Already paid.";

        // Validación de pago total
        if (request.getAmountPaid().compareTo(settlement.getTotalAmount()) < 0) {
            return "ERROR: Insufficient funds. Total due: " + settlement.getTotalAmount();
        }

        Payment payment = Payment.builder()
                .settlement(settlement)
                .amountPaid(request.getAmountPaid())
                .paymentMethod(request.getPaymentMethod())
                .referenceCode(request.getReferenceCode())
                .build();

        paymentRepository.save(payment);
        settlement.setStatus("PAID");
        settlementRepository.save(settlement);

        return "SUCCESS: Payment processed. Status: PAID";
    }

    //  Listar todos los pagos del sistema (Admin view)
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    // Listar historial por contribuyente
    public List<Payment> getPaymentsByTaxpayer(UUID taxpayerId) {
        return paymentRepository.findByTaxpayerId(taxpayerId);
    }
}