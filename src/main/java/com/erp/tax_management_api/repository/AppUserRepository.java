package com.erp.tax_management_api.repository;

import com.erp.tax_management_api.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AppUserRepository extends JpaRepository<AppUser, UUID> {

    // Con solo nombrar el método así, Spring sabe que debe hacer un:
    // SELECT * FROM APP_USERS WHERE EMAIL = ?
    Optional<AppUser> findByEmail(String email);
}