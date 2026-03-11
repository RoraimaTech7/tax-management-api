package com.erp.tax_management_api.repository;

import com.erp.tax_management_api.model.Settlement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Repository
public interface SettlementRepository extends JpaRepository<Settlement, UUID> {

    @Procedure(procedureName = "C##TAX_MANAGEMENT_DB.PRC_GENERATE_SETTLEMENT")
    String generateSettlement(
            @Param("p_taxpayer_id") UUID taxpayerId,
            @Param("p_fiscal_year") Integer fiscalYear,
            @Param("p_base_amount") BigDecimal baseAmount
    );

    @Query("SELECT s FROM Settlement s WHERE s.status IN ('PENDING', 'EXPIRED')")
    List<Settlement> findPendingOrExpiredSettlements();
    List<Settlement> findByTaxpayerIdAndStatus(UUID taxpayerId, String status);

    // Busca todo el historial de un contribuyente específico
    List<Settlement> findAllByTaxpayerId(UUID taxpayerId);


}