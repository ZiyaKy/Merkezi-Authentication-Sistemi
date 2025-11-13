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
public class RedisService {

    private static final Logger log = LoggerFactory.getLogger(RedisService.class);

    @Qualifier("redisTemplateString")
    private final RedisTemplate<String, String> redisTemplate;


    public void blacklistToken(String jwtId, long durationMinutes) {
        if (!StringUtils.hasText(jwtId)) {
            log.warn("blacklistToken çağrıldı ancak jwtId boş.");
            return;
        }
        if (durationMinutes <= 0) {
            log.warn("blacklistToken: Token'ın kalan süresi 0 veya daha az ({} dk). Karalisteye eklenmedi.", durationMinutes);
            return;
        }

        String key = "blacklist:" + jwtId;
        log.warn("Token karalisteye alınıyor (blacklist). Key: {}, Süre: {} dk", key, durationMinutes);
        try {
            redisTemplate.opsForValue().set(key, "true", durationMinutes, TimeUnit.MINUTES);
            log.debug("Karaliste yazma işlemi başarılı: {}", key);
        } catch (Exception e) {
            log.error("##### REDIS'E YAZARKEN (blacklist) HATA OLUŞTU! Key: {}, Hata: {}", key, e.getMessage(), e);
        }
    }

    public boolean isBlacklisted(String jwtId) {
        if (!StringUtils.hasText(jwtId)) return false;

        String key = "blacklist:" + jwtId;
        log.debug("Redis karaliste kontrolü. Key: {}", key);
        String value = null;
        try {
            value = redisTemplate.opsForValue().get(key);
            log.debug("redisTemplate.opsForValue().get({}) sonucu: {}", key, (value != null ? "'" + value + "'" : "null"));
        } catch (Exception e) {
            log.error("##### REDIS'TEN OKURKEN (blacklist get) HATA OLUŞTU! Key: {}, Hata: {}", key, e.getMessage(), e);
            return true;
        }

        boolean isBlacklistedResult = "true".equals(value);
        log.debug("isBlacklisted sonucu ({}) : {}", jwtId, isBlacklistedResult);
        return isBlacklistedResult;
    }

     public void deleteKey(String key) {
        if (StringUtils.hasText(key)) {
            log.debug("Redis'ten key siliniyor. Key: {}", key);
            try {
                redisTemplate.delete(key);
            } catch (Exception e) {
                log.error("##### REDIS DELETE SIRASINDA HATA! Key: {}, Hata: {}", key, e.getMessage(), e);
            }
        }
    }
}

