package com.payroll.pay;
import feign.RequestInterceptor;
import org.springframework.context.annotation.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

@Configuration
public class FeignConfig {
    // Passes the caller's token on to the other services
    @Bean RequestInterceptor tokenRelay() {
        return request -> {
            if (SecurityContextHolder.getContext().getAuthentication() instanceof JwtAuthenticationToken t)
                request.header("Authorization", "Bearer " + t.getToken().getTokenValue());
        };
    }
}
