// GANTI baris package di bawah sesuai package aplikasi Anda,
// lalu letakkan file ini di folder package yang sama dengan class @SpringBootApplication.
package com.example.app;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Memberi cache panjang untuk aset statis ber-hash (/VAADIN/build/**) dan font (/aura/fonts/**).
 * Header ditimpa agar tidak dikembalikan ke no-store oleh Spring Security.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class StaticCacheFilter extends OncePerRequestFilter {

    private static final String CACHE_VALUE = "public, max-age=31536000, immutable";

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return !(path.startsWith("/VAADIN/build/") || path.startsWith("/aura/fonts/"));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        response.setHeader("Cache-Control", CACHE_VALUE);

        chain.doFilter(request, new HttpServletResponseWrapper(response) {
            private boolean blocked(String name) {
                return "Cache-Control".equalsIgnoreCase(name)
                        || "Pragma".equalsIgnoreCase(name)
                        || "Expires".equalsIgnoreCase(name);
            }

            @Override
            public void setHeader(String name, String value) {
                if (!blocked(name)) super.setHeader(name, value);
            }

            @Override
            public void addHeader(String name, String value) {
                if (!blocked(name)) super.addHeader(name, value);
            }
        });
    }
}
