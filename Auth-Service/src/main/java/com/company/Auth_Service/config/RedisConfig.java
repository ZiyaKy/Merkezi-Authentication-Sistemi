package com.company.Auth_Service.config;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary; // <-- @Primary için import
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericToStringSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfig {

    private static final Logger log = LoggerFactory.getLogger(RedisConfig.class);

    @Bean
    public RedisConnectionFactory redisConnectionFactory() {
        String host = "localhost";
        int port = 6379;
        log.info("Redis bağlantısı yapılandırılıyor: {}:{}", host, port);
        return new LettuceConnectionFactory(host, port);
    }

    @Primary // <-- BU SATIRI EKLEDİK
    @Bean("redisTemplateString")
    public RedisTemplate<String, String> redisTemplateString(RedisConnectionFactory redisConnectionFactory) {
        RedisTemplate<String, String> template = new RedisTemplate<>();
        template.setConnectionFactory(redisConnectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new StringRedisSerializer()); // Değer de String olacak
        log.debug("RedisTemplate<String, String> bean'i oluşturuldu. (@Primary)"); // Log'a @Primary ekledik
        return template;
    }

    // redisTemplateInt için @Primary'ye gerek yok çünkü o tipten sadece bir tane var.
    @Bean("redisTemplateInt")
    public RedisTemplate<String, Integer> redisTemplateInt(RedisConnectionFactory redisConnectionFactory) {
        RedisTemplate<String, Integer> template = new RedisTemplate<>();
        template.setConnectionFactory(redisConnectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new GenericToStringSerializer<>(Integer.class)); // Değer Integer olacak
        log.debug("RedisTemplate<String, Integer> bean'i oluşturuldu.");
        return template;
    }
}

