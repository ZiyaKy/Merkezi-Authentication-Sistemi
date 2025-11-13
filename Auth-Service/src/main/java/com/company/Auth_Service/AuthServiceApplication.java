package com.company.Auth_Service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@SpringBootApplication
public class AuthServiceApplication {


    private static final Logger log = LoggerFactory.getLogger(AuthServiceApplication.class);

    public static void main(String[] args) {
        try {
            log.info("AuthServiceApplication başlatılıyor...");
            SpringApplication.run(AuthServiceApplication.class, args);
            log.info("AuthServiceApplication başarıyla başlatıldı.");
        } catch (Exception e) {

            log.error("AuthServiceApplication BAŞLATILAMADI!", e);
        }
    }
}