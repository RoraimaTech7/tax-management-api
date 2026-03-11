package com.erp.tax_management_api.controller;

import com.erp.tax_management_api.dto.ApiResponse;
import com.erp.tax_management_api.dto.SettlementRequest;
import com.erp.tax_management_api.model.Settlement;
import com.erp.tax_management_api.service.SettlementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/settlements")
public class SettlementController {

    @Autowired
    private SettlementService settlementService;

    @PostMapping
    public ResponseEntity<ApiResponse> createSettlement(@RequestBody SettlementRequest request) {
        try {
            String oracleResponse = settlementService.generateSettlement(request);
            if (oracleResponse != null && oracleResponse.startsWith("ERROR")) {
                return ResponseEntity.badRequest().body(new ApiResponse(false, oracleResponse, null, LocalDateTime.now()));
            }
            return ResponseEntity.ok(new ApiResponse(true, oracleResponse, null, LocalDateTime.now()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(new ApiResponse(false, "Error: " + e.getMessage(), null, LocalDateTime.now()));
        }
    }

    @GetMapping("/pending")
    public ResponseEntity<ApiResponse> getPendingSettlements() {
        try {
            List<Settlement> pending = settlementService.getPendingOrExpiredSettlements();
            return ResponseEntity.ok(new ApiResponse(true, "Pending settlements retrieved", pending, LocalDateTime.now()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(new ApiResponse(false, "Error: " + e.getMessage(), null, LocalDateTime.now()));
        }
    }

    // Historial completo por Contribuyente
    @GetMapping("/taxpayer/{taxpayerId}/history")
    public ResponseEntity<List<SettlementRequest>> getTaxpayerHistory(@PathVariable UUID taxpayerId) {
        // El Service se encarga de buscar en Oracle/H2 y devolver la lista
        List<SettlementRequest> history = settlementService.getHistoryByTaxpayer(taxpayerId);
        return ResponseEntity.ok(history);
    }
}