package com.indra.portfolio.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Lightweight admin-key check for endpoints that create/update/delete data
 * (e.g. adding a new project, reading contact messages).
 * Public GET endpoints used by the portfolio website itself stay open.
 * Send header:  X-Admin-Key: <value of ADMIN_API_KEY>
 */
@Component
public class AdminAuthFilter extends OncePerRequestFilter {

    @Value("${app.admin-api-key}")
    private String adminApiKey;

    private static final String HEADER_NAME = "X-Admin-Key";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String path = request.getRequestURI();
        String method = request.getMethod();

        boolean isProtected =
                (path.startsWith("/api/projects") && !method.equals("GET"))
                || path.equals("/api/contact/messages")
                || (path.startsWith("/api/contact/") && (method.equals("PUT") || method.equals("DELETE")));

        if (isProtected) {
            String providedKey = request.getHeader(HEADER_NAME);
            if (providedKey == null || !providedKey.equals(adminApiKey)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json");
                response.getWriter().write(
                        "{\"success\":false,\"message\":\"Invalid or missing admin key\"}");
                return;
            }
        }

        chain.doFilter(request, response);
    }
}
