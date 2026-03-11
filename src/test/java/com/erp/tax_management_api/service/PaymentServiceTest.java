package com.erp.tax_management_api.service;

import com.erp.tax_management_api.dto.PaymentRequest;
import com.erp.tax_management_api.model.Payment;
import com.erp.tax_management_api.model.Settlement;
import com.erp.tax_management_api.repository.PaymentRepository;
import com.erp.tax_management_api.repository.SettlementRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private SettlementRepository settlementRepository;

    @InjectMocks
    private PaymentService paymentService;

    @Test
    void testProcessPayment_Success() {
        // GIVEN
        UUID settlementId = UUID.randomUUID();
        Settlement mockSettlement = new Settlement();
        mockSettlement.setId(settlementId);
        mockSettlement.setTotalAmount(new BigDecimal("100.00"));
        mockSettlement.setStatus("PENDING");

        PaymentRequest request = new PaymentRequest();
        request.setSettlementId(settlementId);
        request.setAmountPaid(new BigDecimal("100.00"));

        when(settlementRepository.findById(settlementId)).thenReturn(Optional.of(mockSettlement));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(i -> i.getArguments()[0]);

        // WHEN
        String result = paymentService.processPayment(request);

        // THEN
        assertFalse(result.startsWith("ERROR"));
        verify(paymentRepository, times(1)).save(any(Payment.class));
    }

    @Test
    void testProcessPayment_InsufficientFunds() {
        // GIVEN
        UUID settlementId = UUID.randomUUID();
        Settlement mockSettlement = new Settlement();
        mockSettlement.setId(settlementId);
        mockSettlement.setTotalAmount(new BigDecimal("100.00"));
        mockSettlement.setStatus("PENDING");

        PaymentRequest request = new PaymentRequest();
        request.setSettlementId(settlementId);
        request.setAmountPaid(new BigDecimal("50.00"));

        when(settlementRepository.findById(settlementId)).thenReturn(Optional.of(mockSettlement));

        // WHEN
        String result = paymentService.processPayment(request);

        // THEN
        assertTrue(result.startsWith("ERROR"));
        verify(paymentRepository, never()).save(any(Payment.class));
    }
} // <-- Esta es la llave que le faltaba a tu archivo