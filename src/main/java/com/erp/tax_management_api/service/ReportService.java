package com.erp.tax_management_api.service;

import com.erp.tax_management_api.dto.AccountStatement;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class ReportService {

    @Autowired
    private AccountStatementService statementService;

    public byte[] generateAccountStatementPdf(UUID taxpayerId) throws Exception {
        // 1. Obtenemos los datos que ya funcionan en tu JSON
        AccountStatement data = statementService.getConsolidatedStatement(taxpayerId);

        // 2. Cargamos el diseño del reporte (.jrxml)
        InputStream reportStream = getClass().getResourceAsStream("/reports/account_statement.jrxml");
        JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);

        // 3. Pasamos los datos generales como parámetros
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("taxpayerName", data.getTaxpayerName());
        parameters.put("taxId", data.getTaxId());
        parameters.put("totalBalance", data.getTotalBalance());

        // 4. Pasamos la lista de liquidaciones como la fuente de datos de la tabla
        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(data.getPendingSettlements());

        // 5. Llenamos el reporte y lo exportamos a bytes
        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, dataSource);
        return JasperExportManager.exportReportToPdf(jasperPrint);
    }
}