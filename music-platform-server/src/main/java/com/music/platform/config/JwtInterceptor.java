package com.music.platform.config;

import com.music.platform.common.utils.JwtUtil;
import com.music.platform.common.utils.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String token = extractToken(request);
        log.info("JwtInterceptor: uri={}, token={}", request.getRequestURI(), token != null ? token.substring(0, Math.min(20, token.length())) + "..." : "null");
        if (StringUtils.hasText(token) && jwtUtil.validateToken(token)) {
            try {
                var claims = jwtUtil.parseToken(token);
                String type = claims.get("type", String.class);
                if (!"access".equals(type)) {
                    log.warn("JwtInterceptor: token type is '{}', not 'access', skipping", type);
                    return true;
                }
                Long userId = claims.get("userId", Long.class);
                String username = claims.get("username", String.class);
                Integer role = claims.get("role", Integer.class);
                UserContext.setCurrentUser(userId, username, role);
                log.info("JwtInterceptor: set user id={}, username={}", userId, username);
            } catch (Exception e) {
                log.warn("JWT parse error: {}", e.getMessage());
            }
        } else {
            log.warn("JwtInterceptor: no valid token found");
        }
        return true;
    }

    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
