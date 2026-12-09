package org.delcom.ifs25059springbootcompetia.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

/**
 * HTTP security. Authentication/role checks are done per endpoint with {@code AuthSession};
 * this chain provides CSRF protection for the REST API and allows the React client to be
 * embedded by the Vaadin root view (same-origin iframe).
 */
@Configuration
public class SecurityConfig {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(Customizer.withDefaults())
            // Spring Security sends X-Frame-Options: DENY by default, which blocks the
            // /app/index.html iframe used by the Vaadin root view.
            .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin))
            .csrf(csrf -> csrf
                // Public, read-only computation endpoint: it does not change server state.
                .ignoringRequestMatchers("/api/recommendations/match")
                // Vaadin Flow protects its own UIDL/heartbeat/push/upload requests with its CSRF token.
                .ignoringRequestMatchers(SecurityConfig::isVaadinInternalRequest)
                .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
            .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
            .formLogin(AbstractHttpConfigurer::disable)
            .httpBasic(AbstractHttpConfigurer::disable);
        return http.build();
    }

    static boolean isVaadinInternalRequest(HttpServletRequest request) {
        return request.getParameter("v-r") != null;
    }
}
