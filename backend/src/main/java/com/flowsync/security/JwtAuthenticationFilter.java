package com.flowsync.security;

import com.flowsync.auth.RefreshSessionService;
import com.flowsync.auth.User;
import com.flowsync.auth.UserRepository;
import com.flowsync.common.CorrelationIdFilter;
import com.flowsync.common.ErrorCode;
import com.flowsync.common.FlowSyncException;
import com.flowsync.common.Redactor;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private static final Logger LOG = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    private static final Set<String> PUBLIC_AUTH = Set.of("/api/auth/register", "/api/auth/login", "/api/auth/refresh");
    private final JwtService jwt;
    private final UserRepository users;
    private final RefreshSessionService sessions;
    private final SecurityErrorWriter errors;
    private final Redactor redactor;
    public JwtAuthenticationFilter(JwtService jwt, UserRepository users, RefreshSessionService sessions,
                                   SecurityErrorWriter errors, Redactor redactor) {
        this.jwt = jwt;
        this.users = users;
        this.sessions = sessions;
        this.errors = errors;
        this.redactor = redactor;
    }

    @Override protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        return PUBLIC_AUTH.contains(path) && "POST".equals(request.getMethod())
                || path.equals("/api/health") || path.startsWith("/swagger-ui") || path.startsWith("/v3/api-docs")
                || path.equals("/api/webhooks/github/actions") || path.equals("/api/webhooks/ingest");
    }

    @Override protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                              FilterChain chain) throws ServletException, IOException {
        var headers = Collections.list(request.getHeaders("Authorization"));
        if (!headers.isEmpty()) {
            try {
                String header = headers.getFirst();
                if (headers.size() != 1 || !header.startsWith("Bearer ") || header.length() > 4103) {
                    throw new FlowSyncException(ErrorCode.TOKEN_INVALID);
                }
                JwtService.VerifiedToken verified = jwt.verify(header.substring(7));
                User user = users.findForAuthenticationById(verified.userId())
                        .orElseThrow(() -> new FlowSyncException(ErrorCode.TOKEN_INVALID));
                if (!user.isEnabled()) { throw new FlowSyncException(ErrorCode.ACCOUNT_DISABLED); }
                if (!sessions.isActive(user, verified.sessionId())) { throw new FlowSyncException(ErrorCode.TOKEN_INVALID); }
                UserPrincipal principal = RefreshSessionService.principal(user, verified.sessionId());
                var authentication = UsernamePasswordAuthenticationToken.authenticated(principal, null, principal.getAuthorities());
                var context = SecurityContextHolder.createEmptyContext();
                context.setAuthentication(authentication);
                SecurityContextHolder.setContext(context);
            } catch (FlowSyncException exception) {
                SecurityContextHolder.clearContext();
                errors.write(request, response, exception.errorCode());
                return;
            } catch (DataAccessException exception) {
                SecurityContextHolder.clearContext();
                LOG.error("Authentication storage failed; correlationId={}",
                        CorrelationIdFilter.correlationId(request), redactor.safeThrowable(exception));
                errors.write(request, response, ErrorCode.SERVICE_UNAVAILABLE);
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
