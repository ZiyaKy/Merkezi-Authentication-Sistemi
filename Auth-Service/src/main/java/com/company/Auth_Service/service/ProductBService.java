package com.company.Auth_Service.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@RequiredArgsConstructor
public class ProductBService {

    private static final Logger log = LoggerFactory.getLogger(ProductBService.class);

    private final WebClient.Builder webClientBuilder;
    private final String ProductBUri = "http://Product-B-service/api/Product/evaluate";

    public String evaluateProduct(String ipAddress, String username) {
        ProductRequest requestBody = new ProductRequest(ipAddress, username);

        log.info("ProductB servisine tehdit değerlendirme isteği gönderiliyor. URI: {}, IP: {}, User: {}",
                ProductBUri, ipAddress, username);

        try {
            return webClientBuilder.build()
                    .post()
                    .uri(ProductBUri)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .onErrorResume(e -> {
                        log.error("ProductB servisine bağlanırken HATA oluştu. URI: {}, Hata: {}",
                                ProductBUri, e.getMessage());
                        return Mono.just("UNKNOWN");
                    })
                    .block();
        } catch (Exception e) {
            log.error("ProductB isteğinde beklenmeyen bir hata (block/timeout?) oluştu. Hata: {}", e.getMessage());
            return "ERROR";
        }
    }

    record ProductRequest(String ipAddress, String username) {}
}
