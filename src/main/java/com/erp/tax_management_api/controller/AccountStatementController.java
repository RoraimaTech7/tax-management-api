package com.erp.tax_management_api.controller;

import com.erp.tax_management_api.dto.AccountStatement;
import com.erp.tax_management_api.service.AccountStatementService;
import com.erp.tax_management_api.service.ReportService; // Importación necesaria
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders; // Para las cabeceras del PDF
import org.springframework.http.HttpStatus; // Para el estado OK
import org.springframework.http.MediaType; // Para definir que es un PDF
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/account-statement")
public class AccountStatementController {

    @Autowired
    private AccountStatementService statementService;

    @Autowired
    private ReportService reportService; // Faltaba inyectar esta variable

    @GetMapping("/{taxpayerId}")
    public ResponseEntity<AccountStatement> getStatement(@PathVariable UUID taxpayerId) {
        return ResponseEntity.ok(statementService.getConsolidatedStatement(taxpayerId));
    }

    @GetMapping("/{taxpayerId}/download")
    public ResponseEntity<byte[]> downloadStatement(@PathVariable UUID taxpayerId) throws Exception {
        byte[] pdf = reportService.generateAccountStatementPdf(taxpayerId);

        HttpHeaders headers = new HttpHeaders();
        // Esto le dice al navegador que descargue el archivo en lugar de solo mostrarlo
        headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=account_statement_" + taxpayerId + ".pdf");
        headers.setContentType(MediaType.APPLICATION_PDF);

        return new ResponseEntity<>(pdf, headers, HttpStatus.OK);
    }
}