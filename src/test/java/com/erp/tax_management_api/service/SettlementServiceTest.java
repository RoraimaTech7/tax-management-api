package com.erp.tax_management_api.service;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import com.erp.tax_management_api.dto.SettlementRequest;
import com.erp.tax_management_api.model.Settlement;
import com.erp.tax_management_api.repository.SettlementRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
public class SettlementServiceTest {

    @Mock
    private SettlementRepository settlementRepository;

    @InjectMocks
    private SettlementService settlementService;

    @Test
    void testGenerateSettlement_Success() {
        // GIVEN: El objeto que llega desde el controlador
        SettlementRequest request = new SettlementRequest();
        request.setTaxpayerId(UUID.randomUUID());
        request.setFiscalYear(2026);
        request.setBaseAmount(new BigDecimal("1000.00"));

        String mockResponse = "SETTLEMENT_SUCCESSFUL";

        // Simulamos que el repositorio ejecuta el procedimiento y devuelve éxito
        when(settlementRepository.generateSettlement(any(), anyInt(), any()))
                .thenReturn(mockResponse);

        // WHEN: Ejecutamos el servicio
        String result = settlementService.generateSettlement(request);

        // THEN: Validamos que el resultado sea el esperado
        assertEquals(mockResponse, result);
        verify(settlementRepository, times(1)).generateSettlement(
                request.getTaxpayerId(),
                request.getFiscalYear(),
                request.getBaseAmount()
        );
    }

    @Test
    void testGetPendingOrExpiredSettlements() {
        // GIVEN: Una lista simulada de deudas
        Settlement s = new Settlement();
        s.setStatus("PENDING");
        when(settlementRepository.findPendingOrExpiredSettlements()).thenReturn(List.of(s));

        // WHEN: Llamamos al método del servicio
        List<Settlement> result = settlementService.getPendingOrExpiredSettlements();

        // THEN: Verificamos que la lista no sea nula y tenga datos
        assertFalse(result.isEmpty());
        assertEquals("PENDING", result.get(0).getStatus());
    }
}