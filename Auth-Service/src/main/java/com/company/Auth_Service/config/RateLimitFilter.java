package com.company.Auth_Service.config;

import com.company.Auth_Service.service.RateLimiterService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private static final int SC_TOO_MANY_REQUESTS = 429;

    private static final Logger log = LoggerFactory.getLogger(RateLimitFilter.class);

    private final RateLimiterService rateLimiterService;

    public RateLimitFilter(RateLimiterService rateLimiterService) {
        this.rateLimiterService = rateLimiterService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String key = request.getRemoteAddr();
        log.debug("Rate limit kontrol ediliyor. Key (IP): {}", key);

        if (!rateLimiterService.isAllowed(key)) {
            log.warn("Rate limit aşıldı! Engellenen IP: {}", key);

            response.setStatus(SC_TOO_MANY_REQUESTS);
            response.getWriter().write("Çok fazla istek yaptınız. Lütfen bekleyin.");
            return;
        }

        filterChain.doFilter(request, response);
    }
}
