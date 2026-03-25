package com.pme.ms_product.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class InternalKeyFilter extends OncePerRequestFilter {

    @Value("${internal.api.key:}")
    private String expectedKey;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        if (expectedKey != null && !expectedKey.isEmpty()) {
            String provided = request.getHeader("X-Internal-Key");
            if (!expectedKey.equals(provided)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Forbidden: missing or invalid internal key");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}
