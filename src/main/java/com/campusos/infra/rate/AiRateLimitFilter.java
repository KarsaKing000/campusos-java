package com.campusos.infra.rate;

import com.campusos.infra.cache.CacheAsideService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;

@Component
public class AiRateLimitFilter extends OncePerRequestFilter {
    private final CacheAsideService cache;
    private final int maxRequests;
    private final Duration window;

    public AiRateLimitFilter(CacheAsideService cache,
                             @Value("${campusos.rate-limit.requests:20}") int maxRequests,
                             @Value("${campusos.rate-limit.window-seconds:60}") long windowSeconds) {
        this.cache = cache; this.maxRequests = maxRequests; this.window = Duration.ofSeconds(windowSeconds);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (!request.getRequestURI().startsWith("/api/ai")) { chain.doFilter(request, response); return; }
        String principal = SecurityContextHolder.getContext().getAuthentication() == null
                ? request.getRemoteAddr() : SecurityContextHolder.getContext().getAuthentication().getName();
        long count = cache.increment("campusos:rate:ai:" + principal, window);
        if (count > maxRequests) {
            response.setStatus(429); response.setHeader("Retry-After", Long.toString(window.toSeconds()));
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":\"RATE_LIMITED\",\"message\":\"AI request rate limit exceeded\"}");
            return;
        }
        chain.doFilter(request, response);
    }
}
