package com.company.Auth_Service.service;

import com.company.Auth_Service.entity.ProductAClient;
import com.company.Auth_Service.repository.ProductAClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@RequiredArgsConstructor
public class ProductAService {

    private static final Logger log = LoggerFactory.getLogger(ProductAService.class);

    private final ProductAClientRepository repository;

    public ProductAClient createClient(String clientId, String clientSecret) {
        log.info("Yeni ProductA client oluşturuluyor. ClientID: {}", clientId);
        ProductAClient client = new ProductAClient();
        client.setClientId(clientId);
        client.setClientSecret(clientSecret);
        client.setActive(true);
        ProductAClient savedClient = repository.save(client);
        log.info("Yeni ProductA client veritabanına kaydedildi. ClientID: {}", savedClient.getClientId());
        return savedClient;
    }

    public boolean validateClient(String clientId, String clientSecret) {
        log.debug("ProductA client doğrulanıyor. ClientID: {}", clientId);
        boolean isValid = repository.findByClientId(clientId)
                .map(client -> client.isActive() && client.getClientSecret().equals(clientSecret))
                .orElse(false);

        if (!isValid) {
            log.warn("ProductA client doğrulaması BAŞARISIZ. ClientID: {}", clientId);
        }

        return isValid;
    }
}