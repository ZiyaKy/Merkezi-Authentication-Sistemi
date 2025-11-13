package com.company.Auth_Service.service;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class FloodDetectionService {

    private static final Logger log = LoggerFactory.getLogger(FloodDetectionService.class);


    @Qualifier("redisTemplateInt")
    private final RedisTemplate<String, Integer> redisTemplate;

    private static final int MAX_ATTEMPTS = 10;
    private static final long BLOCK_DURATION_MINUTES = 5;

    public void recordFailedAttempt(String ipAddress) {
        if (!StringUtils.hasText(ipAddress)) {
            log.warn("Flood kaydı için geçersiz ipAddress (null veya boş)");
            return;
        }
        String key = "flood:" + ipAddress.trim();
        log.debug("Başarısız giriş denemesi kaydediliyor. Key: {}", key);
        try {
            Long attempts = redisTemplate.opsForValue().increment(key);

            if (attempts != null) {
                if (attempts == 1) {
                    redisTemplate.expire(key, BLOCK_DURATION_MINUTES, TimeUnit.MINUTES);
                    log.info("Flood sayacı başlatıldı. Key: {}, Süre: {} dk", key, BLOCK_DURATION_MINUTES);
                }
                log.debug("Deneme sayısı arttırıldı. Key: {}, Yeni Sayı: {}", key, attempts);
                if (attempts >= MAX_ATTEMPTS) {
                    log.warn("Flood limiti AŞILDI! IP engellendi (süresi dolana kadar). Key: {}, Limit: {}", key, MAX_ATTEMPTS);
                }
            } else {
                log.error("Redis increment işlemi (Integer) null döndü! Key: {}", key);
            }
        } catch (Exception e) {
            log.error("##### REDIS FLOOD KAYDI (increment) SIRASINDA HATA! Key: {}, Hata: {}", key, e.getMessage(), e);
        }
    }

    public boolean isBlocked(String ipAddress) {
        if (!StringUtils.hasText(ipAddress)) {
            log.warn("Flood kontrolü için geçersiz ipAddress (null veya boş)");
            return true;
        }
        String key = "flood:" + ipAddress.trim();
        Integer attempts = null;
        try {
            attempts = redisTemplate.opsForValue().get(key);
            log.debug("Flood engelleme kontrolü. Key: {}, Mevcut Sayı: {}", key, attempts);
        } catch (Exception e) {
            log.error("##### REDIS FLOOD KONTROLÜ (get) SIRASINDA HATA! Key: {}, Hata: {}", key, e.getMessage(), e);
            return true;
        }

        boolean blocked = attempts != null && attempts >= MAX_ATTEMPTS;
        if(blocked) {
            log.warn("Flood kontrolü: IP ENGELLİ. Key: {}, Sayı: {}, Limit: {}", key, attempts, MAX_ATTEMPTS);
        } else {
            log.debug("Flood kontrolü: IP engelli değil. Key: {}, Sayı: {}", key, attempts);
        }
        return blocked;
    }

    public void resetAttempts(String ipAddress) {
        if (!StringUtils.hasText(ipAddress)) {
            log.warn("Flood sıfırlama için geçersiz ipAddress (null veya boş)");
            return;
        }
        String key = "flood:" + ipAddress.trim();
        log.info("Flood sayacı sıfırlanıyor. Key: {}", key);
        try {
            redisTemplate.delete(key);
        } catch (Exception e) {
            log.error("##### REDIS FLOOD SIFIRLAMA (delete) SIRASINDA HATA! Key: {}, Hata: {}", key, e.getMessage(), e);
        }
    }
}
