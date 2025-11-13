package com.company.Auth_Service.controller;

import com.company.Auth_Service.dto.RegisterRequest;
import com.company.Auth_Service.entity.User;
import com.company.Auth_Service.service.AuthenticationService;
import com.company.Auth_Service.service.RateLimiterService;
import com.company.Auth_Service.service.RedisService;
import com.company.Auth_Service.service.ProductBService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final AuthenticationService authenticationService;
    private final AuthenticationManager authenticationManager;
    private final RateLimiterService rateLimiterService;
    private final ProductBService productBService;
    private final JwtDecoder jwtDecoder;
    private final RedisService redisService;

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterRequest request) {
        log.info("Yeni kayıt isteği alındı. E-posta: {}", request.getEmail());
        try {
            authenticationService.register(request);
            return ResponseEntity.ok("Kayıt başarılı!");
        } catch (RuntimeException e) {
            log.error("Kayıt sırasında hata oluştu: {}", e.getMessage());
            return ResponseEntity.status(400).body(e.getMessage());
        }
    }


    @GetMapping("/profile")
    public ResponseEntity<?> getProfile() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || !(authentication.getPrincipal() instanceof Jwt)) {
            log.warn("Profil isteği reddedildi: Geçerli JWT bulunamadı veya kullanıcı doğrulanmamış.");
            return ResponseEntity.status(HttpServletResponse.SC_UNAUTHORIZED).body("Yetkisiz erişim.");
        }

        Jwt jwt = (Jwt) authentication.getPrincipal();
        String email = jwt.getSubject();
        String jwtId = jwt.getId();

        if (jwtId != null && redisService.isBlacklisted(jwtId)) {
            log.warn("Karalistedeki JWT ile profil isteği denemesi. JTI: {}", jwtId);
            return ResponseEntity.status(HttpServletResponse.SC_UNAUTHORIZED).body("Geçersiz token (oturum sonlandırılmış).");
        }

        log.debug("Profil bilgisi isteği alındı. JWT Subject (E-posta): {}", email);

        try {
            User user = authenticationService.getProfileByEmail(email);
            return ResponseEntity.ok(user);
        } catch (UsernameNotFoundException e) {
            log.error("Profil alınamadı: JWT'deki kullanıcı ({}) veritabanında bulunamadı!", email);
            return ResponseEntity.status(HttpServletResponse.SC_NOT_FOUND).body("Kullanıcı bulunamadı.");
        } catch (Exception e) {
            log.error("Profil alınırken beklenmedik bir hata oluştu: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpServletResponse.SC_INTERNAL_SERVER_ERROR).body("Sunucu hatası.");
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(@RequestHeader("Authorization") String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.badRequest().body("Geçersiz token formatı.");
        }

        String token = authHeader.substring(7); // Bu JWT

        try {
            Jwt jwt = jwtDecoder.decode(token);
            String jwtId = jwt.getId();
            Instant expiry = jwt.getExpiresAt();

            if (jwtId == null) {
                log.warn("Logout isteği alındı ancak JWT'nin JTI claim'i yok. Karalisteye eklenemiyor.");
                return ResponseEntity.ok("Çıkış başarılı (ancak token JTI'sız).");
            }

            if (expiry == null) {
                log.warn("Logout isteği alındı ancak JWT'nin son kullanma tarihi (exp) yok. Süre hesaplanamıyor.");
                long durationMinutes = TimeUnit.DAYS.toMinutes(1);
                log.info("Çıkış isteği alındı. JWT karalisteye alınıyor (varsayılan süre). ID: {}, Süre: {} dk", jwtId, durationMinutes);
                redisService.blacklistToken(jwtId, durationMinutes);
                return ResponseEntity.ok("Çıkış başarılı, token geçersiz kılındı (karalisteye eklendi).");
            }

            long remainingMinutes = Duration.between(Instant.now(), expiry).toMinutes();

            if (remainingMinutes > 0) {
                log.info("Çıkış isteği alındı. JWT karalisteye alınıyor. ID: {}, Kalan Süre: {} dk", jwtId, remainingMinutes);
                redisService.blacklistToken(jwtId, remainingMinutes);
            } else {
                log.info("Çıkış isteği alındı, ancak JWT zaten süresi dolmuş veya dolmak üzere ({} dk kaldı). Karalisteye eklenmedi.", remainingMinutes);
            }

            return ResponseEntity.ok("Çıkış başarılı, token geçersiz kılındı (karalisteye eklendi).");

        } catch (JwtException e) {
            log.error("Logout sırasında geçersiz JWT formatı veya parse hatası: {}", e.getMessage());
            return ResponseEntity.badRequest().body("Geçersiz token.");
        } catch (Exception e) {
            log.error("Logout sırasında beklenmedik bir hata oluştu: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpServletResponse.SC_INTERNAL_SERVER_ERROR).body("Çıkış işlemi sırasında hata oluştu.");
        }
    }
}

