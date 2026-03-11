package com.erp.tax_management_api.repository;

import com.erp.tax_management_api.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID> {


    // Buscamos pagos entrando a la liquidación (settlement) y luego al contribuyente (taxpayer)
    @Query("SELECT p FROM Payment p WHERE p.settlement.taxpayer.id = :taxpayerId")
    List<Payment> findByTaxpayerId(@Param("taxpayerId") UUID taxpayerId);
    List<Payment> findBySettlementTaxpayerId(UUID taxpayerId);
}