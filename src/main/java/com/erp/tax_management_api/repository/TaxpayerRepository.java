package com.erp.tax_management_api.repository;

import com.erp.tax_management_api.model.Taxpayer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface TaxpayerRepository extends JpaRepository<Taxpayer, UUID> {
}