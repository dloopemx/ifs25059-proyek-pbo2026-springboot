package org.delcom.ifs25059springbootcompetia.config;

import jakarta.servlet.Filter;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.security.web.header.HeaderWriterFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Builds the real SecurityFilterChain in a minimal Spring context (no web server, no database). */
class SecurityConfigTest {

    @Configuration
    @EnableWebSecurity
    @Import(SecurityConfig.class)
    static class MinimalSecurityContext {
        @Bean CorsConfigurationSource corsConfigurationSource() {
            UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
            source.registerCorsConfiguration("/api/**", new CorsConfiguration().applyPermitDefaultValues());
            return source;
        }
    }

    @Test void filterChainKeepsCsrfHeadersAndCorsButNoFormOrBasicLogin() {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(MinimalSecurityContext.class)) {
            List<Filter> filters = context.getBean(SecurityFilterChain.class).getFilters();
            assertTrue(filters.stream().anyMatch(CsrfFilter.class::isInstance));
            assertTrue(filters.stream().anyMatch(HeaderWriterFilter.class::isInstance));
            assertTrue(filters.stream().anyMatch(CorsFilter.class::isInstance));
            assertFalse(filters.stream().anyMatch(UsernamePasswordAuthenticationFilter.class::isInstance));
            assertFalse(filters.stream().anyMatch(BasicAuthenticationFilter.class::isInstance));
        }
    }
}
