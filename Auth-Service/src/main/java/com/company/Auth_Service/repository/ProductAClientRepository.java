package com.company.Auth_Service.repository;

import com.company.Auth_Service.entity.ProductAClient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductAClientRepository extends JpaRepository<ProductAClient, Long> {
    Optional<ProductAClient> findByClientId(String clientId);
}
