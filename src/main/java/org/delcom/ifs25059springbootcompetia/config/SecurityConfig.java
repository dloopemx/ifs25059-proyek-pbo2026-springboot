package org.delcom.ifs25059springbootcompetia.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;

import java.util.Set;

/**
 * HTTP security. Authentication/role checks are done per endpoint with {@code AuthSession}.
 * The REST API (/api/**) requires a CSRF token for every state-changing request; the token is
 * stored server-side in the HTTP session and handed to the React client by GET /api/auth/csrf.
 * Vaadin Flow requests are protected by Vaadin's own CSRF token. The React client is embedded
 * by the Vaadin root view, so framing is allowed for the same origin only.
 */
@Configuration
public class SecurityConfig {
    static final String CSRF_HEADER = "X-XSRF-TOKEN";
    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS", "TRACE");

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        HttpSessionCsrfTokenRepository tokenRepository = new HttpSessionCsrfTokenRepository();
        tokenRepository.setHeaderName(CSRF_HEADER);
        http
            .cors(Customizer.withDefaults())
            .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin))
            .csrf(csrf -> csrf
                .requireCsrfProtectionMatcher(SecurityConfig::requiresCsrfToken)
                .csrfTokenRepository(tokenRepository)
                .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
            .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
            .formLogin(AbstractHttpConfigurer::disable)
            .httpBasic(AbstractHttpConfigurer::disable);
        return http.build();
    }

    /** Every non-safe request to the REST API must carry the CSRF token. */
    static boolean requiresCsrfToken(HttpServletRequest request) {
        return request.getRequestURI().startsWith(request.getContextPath() + "/api/")
                && !SAFE_METHODS.contains(request.getMethod());
    }
}
