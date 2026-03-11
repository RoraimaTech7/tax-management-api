package com.erp.tax_management_api.controller;

import com.erp.tax_management_api.dto.ApiResponse;
import com.erp.tax_management_api.dto.PaymentRequest;
import com.erp.tax_management_api.model.Payment;
import com.erp.tax_management_api.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    // POST: Registrar un nuevo pago
    @PostMapping
    public ResponseEntity<ApiResponse> createPayment(@RequestBody PaymentRequest request) {
        try {
            String result = paymentService.processPayment(request);
            if (result.startsWith("ERROR")) {
                return ResponseEntity.badRequest().body(
                        new ApiResponse(false, result, null, LocalDateTime.now())
                );
            }
            return ResponseEntity.ok(
                    new ApiResponse(true, result, null, LocalDateTime.now())
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse(false, "Critical error: " + e.getMessage(), null, LocalDateTime.now())
            );
        }
    }

    // GET: Listar TODOS los pagos registrados (Ruta: /api/payments)
    @GetMapping
    public ResponseEntity<ApiResponse> getAllPayments() {
        try {
            List<Payment> payments = paymentService.getAllPayments();
            return ResponseEntity.ok(
                    new ApiResponse(true, "All payments retrieved successfully", payments, LocalDateTime.now())
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse(false, "Error retrieving payments: " + e.getMessage(), null, LocalDateTime.now())
            );
        }
    }

    // GET: Historial de pagos por contribuyente (Ruta: /api/payments/taxpayer/{id})
    @GetMapping("/taxpayer/{taxpayerId}")
    public ResponseEntity<ApiResponse> getPaymentHistory(@PathVariable UUID taxpayerId) {
        try {
            List<Payment> history = paymentService.getPaymentsByTaxpayer(taxpayerId);
            return ResponseEntity.ok(
                    new ApiResponse(true, "Payment history retrieved successfully", history, LocalDateTime.now())
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse(false, "Error retrieving history: " + e.getMessage(), null, LocalDateTime.now())
            );
        }
    }
}