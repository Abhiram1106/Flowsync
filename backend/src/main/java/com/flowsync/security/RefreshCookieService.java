package com.flowsync.security;

import com.flowsync.common.ErrorCode;
import com.flowsync.common.FlowSyncException;
import com.flowsync.config.FlowSyncProperties;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

@Component
public class RefreshCookieService {
    private static final String NAME = "__Secure-flowsync-refresh";
    private static final String PATH = "/api/auth/refresh";
    private final FlowSyncProperties properties;
    private final Clock clock;
    public RefreshCookieService(FlowSyncProperties properties, Clock clock) {
        this.properties = properties;
        this.clock = clock;
    }

    public void set(HttpServletResponse response, String token, Instant expiresAt) {
        long seconds = Math.max(0, Duration.between(clock.instant(), expiresAt).getSeconds());
        response.addHeader(HttpHeaders.SET_COOKIE, cookie(token, seconds).toString());
        response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
    }

    public void clear(HttpServletResponse response) {
        response.addHeader(HttpHeaders.SET_COOKIE, cookie("", 0).toString());
        response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
    }

    public String read(HttpServletRequest request) {
        String value = null;
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (NAME.equals(cookie.getName())) {
                    if (value != null) { throw new FlowSyncException(ErrorCode.REFRESH_TOKEN_INVALID); }
                    value = cookie.getValue();
                }
            }
        }
        return value;
    }

    public void requireTrustedRefreshOrigin(HttpServletRequest request) {
        String origin = request.getHeader(HttpHeaders.ORIGIN);
        if (origin == null || !properties.getSecurity().getAllowedOrigins().contains(origin)
                || "cross-site".equalsIgnoreCase(request.getHeader("Sec-Fetch-Site"))) {
            throw new FlowSyncException(ErrorCode.ACCESS_DENIED);
        }
    }

    private ResponseCookie cookie(String value, long seconds) {
        return ResponseCookie.from(NAME, value).httpOnly(true).secure(true).sameSite("Strict")
                .path(PATH).maxAge(seconds).build();
    }
}
