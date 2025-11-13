package com.company.Auth_Service.service;

import com.company.Auth_Service.dto.RegisterRequest;
import com.company.Auth_Service.entity.User;
import com.company.Auth_Service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UsernameNotFoundException; // Düzeltildi
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private static final Logger log = LoggerFactory.getLogger(AuthenticationService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    // RedisService bağımlılığı buradan kaldırıldı, çünkü logout artık AuthController'da.

    /**
     * Yeni bir kullanıcıyı veritabanına kaydeder.
     *
     * @param request Kayıt bilgileri (username, email, password)
     */
    public void register(RegisterRequest request) {
        log.info("Yeni kullanıcı kayıt işlemi başladı. E-posta: {}", request.getEmail());
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            log.warn("Kayıt başarısız: E-posta zaten mevcut. E-posta: {}", request.getEmail());
            // Daha spesifik bir exception fırlatmak daha iyi olabilir (örn: EmailAlreadyExistsException)
            throw new RuntimeException("Bu e-posta ile zaten bir kullanıcı kayıtlı");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // Yeni kullanıcıya varsayılan "ROLE_USER" rolünü ekle
        user.setRoles(Collections.singleton("ROLE_USER"));

        userRepository.save(user);
        log.info("Yeni kullanıcı başarıyla veritabanına kaydedildi. E-posta: {}", user.getEmail());
    }

    /**
     * Verilen e-posta adresine sahip kullanıcının profil bilgilerini getirir.
     *
     * @param email Aranacak kullanıcının e-postası
     * @return User entity'si
     */
    public User getProfileByEmail(String email) {
        log.debug("Profil bilgisi veritabanından alınıyor. E-posta: {}", email);
        return userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.warn("Profil isteği başarısız: Kullanıcı bulunamadı. E-posta: {}", email);
                    // Spring Security'nin standart exception'ını kullanmak daha iyi
                    return new UsernameNotFoundException("Kullanıcı bulunamadı: " + email);
                });
    }
}



