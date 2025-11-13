package com.company.Auth_Service.repository;

import com.company.Auth_Service.entity.ProductBClient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductBClientRepository extends JpaRepository<ProductBClient, Long> {
    Optional<ProductBClient> findByClientId(String clientId);
}
