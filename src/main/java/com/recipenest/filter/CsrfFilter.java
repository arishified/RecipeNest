package com.recipenest.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;

@WebFilter("/*")
public class CsrfFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(CsrfFilter.class);
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    public static final String CSRF_SESSION_ATTR = "csrfToken";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        // Security headers
        res.setHeader("X-Content-Type-Options", "nosniff");
        res.setHeader("X-Frame-Options", "SAMEORIGIN");

        HttpSession session = req.getSession(true);
        String sessionToken = (String) session.getAttribute(CSRF_SESSION_ATTR);
        if (sessionToken == null) {
            sessionToken = generateToken();
            session.setAttribute(CSRF_SESSION_ATTR, sessionToken);
        }

        if ("POST".equalsIgnoreCase(req.getMethod())) {
            String requestToken = req.getParameter("csrfToken");
            if (requestToken == null) {
                requestToken = req.getHeader("X-CSRF-Token");
            }

            if (requestToken == null || !sessionToken.equals(requestToken)) {
                logger.warn("Blocked POST request with invalid/missing CSRF token on URI: {}", req.getRequestURI());
                res.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid or missing CSRF security token.");
                return;
            }
        }

        chain.doFilter(request, response);
    }

    public static String generateToken() {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}