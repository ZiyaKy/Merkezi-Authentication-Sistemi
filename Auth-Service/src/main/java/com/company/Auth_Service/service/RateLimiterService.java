package com.company.Auth_Service.service;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.concurrent.TimeUnit;


@Service
@RequiredArgsConstructor
public class RateLimiterService {

    private static final Logger log = LoggerFactory.getLogger(RateLimiterService.class);


    @Qualifier("redisTemplateString")
    private final RedisTemplate<String, String> redisTemplate;

    private static final int MAX_REQUESTS = 5;
    private static final long WINDOW_DURATION_SECONDS = 60;

    public boolean isAllowed(String keyIdentifier) {
        if (!StringUtils.hasText(keyIdentifier)) {
            log.warn("Rate limit kontrolü için geçersiz keyIdentifier (null veya boş)");
            return false;
        }
        String key = "RATE_LIMIT:" + keyIdentifier.trim();
        ValueOperations<String, String> ops = redisTemplate.opsForValue();

        log.debug("Rate limit kontrol ediliyor: Key={}", key);

        Long currentCount = null;
        try {
            currentCount = ops.increment(key);
            log.debug("Redis increment işlemi başarılı görünüyor. Key={}, New Count={}", key, currentCount);
        } catch (Exception e) {
            log.error("##### REDIS INCREMENT İŞLEMİNDE HATA! Rate limit kontrol edilemedi! Key={}, Hata: {}", key, e.getMessage(), e);
            return false;
        }


        if (currentCount != null && currentCount == 1) {
            log.info("Yeni rate limit penceresi başlatıldı. Key={}", key);
            try {redisTemplate.expire(key, WINDOW_DURATION_SECONDS, TimeUnit.SECONDS);
            } catch (Exception e) {
                log.error("##### REDIS EXPIRE İŞLEMİNDE HATA! Zaman aşımı ayarlanamadı! Key={}, Hata: {}", key, e.getMessage(), e);

            }
        }

        boolean allowed = currentCount != null && currentCount <= MAX_REQUESTS;

        if (!allowed) {
            log.warn("Rate limit aşıldı! Engellendi. Key={}, Count={}", key, currentCount);
        } else {
            log.debug("Rate limit izni verildi. Key={}, Count={}", key, currentCount);
        }

        return allowed;
    }

    public void resetRateLimit(String keyIdentifier) {
        if (!StringUtils.hasText(keyIdentifier)) {
            log.warn("Rate limit sıfırlama için geçersiz keyIdentifier (null veya boş)");
            return;
        }
        String key = "RATE_LIMIT:" + keyIdentifier.trim();
        log.info("Rate limit sıfırlanıyor. Key={}", key);
        try {
            redisTemplate.delete(key);
        } catch (Exception e) {
            log.error("##### REDIS DELETE İŞLEMİNDE HATA! Rate limit sıfırlanamadı! Key={}, Hata: {}", key, e.getMessage(), e);
        }
    }
}


