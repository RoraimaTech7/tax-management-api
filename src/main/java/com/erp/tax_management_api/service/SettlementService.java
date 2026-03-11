package com.erp.tax_management_api.service;

import com.erp.tax_management_api.dto.SettlementRequest;
import com.erp.tax_management_api.model.Settlement;
import com.erp.tax_management_api.repository.SettlementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.stream.Collectors;

import java.util.List;
import java.util.UUID;

@Service
public class SettlementService {

    @Autowired
    private SettlementRepository settlementRepository;

    @Transactional
    public String generateSettlement(SettlementRequest request) {
        return settlementRepository.generateSettlement(
                request.getTaxpayerId(),
                request.getFiscalYear(),
                request.getBaseAmount()
        );
    }

    public List<Settlement> getPendingOrExpiredSettlements() {
        return settlementRepository.findPendingOrExpiredSettlements();
    }

    public List<SettlementRequest> getHistoryByTaxpayer(UUID taxpayerId) {
        // 1. Buscamos todas las liquidaciones en la base de datos
        // Asumiendo que tu repositorio tiene un método para buscar por contribuyente
        return settlementRepository.findAllByTaxpayerId(taxpayerId)
                .stream()
                .map(s -> {
                    // 2. Convertimos la entidad 'Settlement' a 'SettlementRequest' (o DTO)
                    SettlementRequest dto = new SettlementRequest();
                    dto.setTaxpayerId(s.getTaxpayer().getId());
                    dto.setFiscalYear(s.getFiscalYear());
                    dto.setBaseAmount(s.getBaseAmount());
                    // Añade los campos que necesites mostrar en el historial
                    return dto;
                })
                .collect(Collectors.toList());
    }
}