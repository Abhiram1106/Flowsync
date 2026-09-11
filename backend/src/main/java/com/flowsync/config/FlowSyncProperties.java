package com.flowsync.config;

import jakarta.annotation.PostConstruct;
import java.net.URI;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@ConfigurationProperties(prefix = "flowsync")
public class FlowSyncProperties {
    private final Auth auth = new Auth();
    private final Webhook webhook = new Webhook();
    private final Websocket websocket = new Websocket();
    private final Analytics analytics = new Analytics();
    private final Incident incident = new Incident();
    private final RateLimit rateLimit = new RateLimit();
    private final Security security = new Security();
    private final Seed seed = new Seed();

    @Getter @Setter
    public static class Auth {
        private String jwtSecret;
        private long accessTokenTtlMs = 900_000;
        private long refreshTokenTtlMs = 604_800_000;
        private int bcryptStrength = 12;
        private int minimumPasswordLength = 10;
        private int maximumRefreshSessions = 5;
        private int maximumRefreshRotations = 1024;
    }

    @Getter @Setter
    public static class Webhook {
        private String encryptionKey;
        private int auditRetentionDays = 30;
        private int maximumBodyBytes = 1_048_576;
        private URI publicBaseUrl = URI.create("https://localhost:8443");
    }

    @Getter @Setter
    public static class Websocket {
        private int ticketTtlSeconds = 60;
        private int maximumSessionsPerUser = 5;
        private int maximumSubscriptions = 20;
        private int maximumFrameBytes = 8_192;
        private int idleTimeoutSeconds = 90;
        private int maximumTickets = 10_000;
    }

    @Getter @Setter
    public static class Analytics {
        private int windowSize = 20;
        private int lookbackDays = 30;
        private int minimumSamples = 5;
        private int recentWindowSize = 5;
        private int streakWindowSize = 200;
        private int currentDurationSamples = 3;
        private int baselineWindowSize = 20;
        private int baselineMinimumSamples = 5;
        private double successWeight = 55;
        private double recentWeight = 25;
        private double durationWeight = 20;
        private int streakPenalty = 5;
        private int maximumPenalizedStreak = 5;
        private List<Double> durationRatioCutoffs = List.of(1.10, 1.25, 1.50);
        private List<Double> durationFactors = List.of(1.00, 0.60, 0.30, 0.00);
        private int excellentMinimum = 95;
        private int healthyMinimum = 80;
        private int warningMinimum = 60;
        private double regressionPercent = 50;
        private long regressionMinimumDeltaSeconds = 30;
        private long longRunningFloorSeconds = 600;
        private double longRunningMultiplier = 2;
        private long longRunningScanDelayMs = 60_000;
    }

    @Getter @Setter
    public static class Incident {
        private int failureThreshold = 3;
        private int maximumNotes = 200;
        private int maximumNoteLength = 2_000;
    }

    @Getter @Setter
    public static class RateLimit {
        private int authPerMinute = 5;
        private int webhookPerMinute = 120;
        private int searchPerMinute = 30;
        private int authenticatedPerMinute = 300;
        private int maximumBuckets = 100_000;
        private int bucketIdleMinutes = 10;
    }

    @Getter @Setter
    public static class Security {
        private List<String> allowedOrigins = List.of("https://localhost:5173");
        private boolean serveHttps = true;
    }

    @Getter @Setter
    public static class Seed {
        private boolean enabled;
        private String adminEmail = "";
        private String adminPassword = "";
        private String userEmail = "";
        private String userPassword = "";
    }

    @PostConstruct
    public void validate() {
        validateKey(auth.jwtSecret, "JWT_SECRET", false);
        validateKey(webhook.encryptionKey, "WEBHOOK_ENCRYPTION_KEY", true);
        require(auth.accessTokenTtlMs > 0 && auth.accessTokenTtlMs <= 900_000,
                "JWT_EXPIRATION_MS must be between 1 and 900000");
        require(auth.refreshTokenTtlMs > auth.accessTokenTtlMs
                        && auth.refreshTokenTtlMs <= 604_800_000,
                "REFRESH_TOKEN_EXPIRATION_MS must exceed access TTL and not exceed seven days");
        require(auth.bcryptStrength == 12 && auth.minimumPasswordLength >= 10
                        && auth.maximumRefreshSessions > 0 && auth.maximumRefreshSessions <= 20
                        && auth.maximumRefreshRotations >= 1 && auth.maximumRefreshRotations <= 2048,
                "Invalid password/session policy");
        require(webhook.auditRetentionDays > 0 && webhook.maximumBodyBytes > 0,
                "Invalid webhook retention or body limit");
        validateOrigin(webhook.publicBaseUrl.toString());
        require(security.allowedOrigins != null && !security.allowedOrigins.isEmpty(),
                "CORS_ALLOWED_ORIGINS must contain explicit origins");
        security.allowedOrigins.forEach(FlowSyncProperties::validateOrigin);
        if (security.serveHttps) {
            require("https".equals(webhook.publicBaseUrl.getScheme()),
                    "PUBLIC_BASE_URL must use HTTPS when SERVE_HTTPS=true");
            require(security.allowedOrigins.stream().allMatch(o -> o.startsWith("https://")),
                    "CORS_ALLOWED_ORIGINS must use HTTPS when SERVE_HTTPS=true");
        }
        require(websocket.ticketTtlSeconds > 0 && websocket.ticketTtlSeconds <= 60
                        && websocket.maximumSessionsPerUser > 0 && websocket.maximumSubscriptions > 0
                        && websocket.maximumFrameBytes > 0 && websocket.idleTimeoutSeconds > 0
                        && websocket.maximumTickets > 0, "Invalid WebSocket limits");
        require(analytics.minimumSamples >= 5 && analytics.windowSize >= analytics.minimumSamples
                        && analytics.recentWindowSize > 0 && analytics.lookbackDays > 0
                        && analytics.streakWindowSize >= analytics.windowSize
                        && analytics.currentDurationSamples > 0 && analytics.baselineMinimumSamples >= 5
                        && analytics.baselineWindowSize >= analytics.baselineMinimumSamples,
                "Invalid analytics sample windows");
        require(analytics.successWeight >= 0 && analytics.recentWeight >= 0
                        && analytics.durationWeight >= 0
                        && Math.abs(analytics.successWeight + analytics.recentWeight
                        + analytics.durationWeight - 100) < 0.0001,
                "Analytics weights must be nonnegative and total 100");
        require(analytics.warningMinimum >= 0 && analytics.warningMinimum < analytics.healthyMinimum
                        && analytics.healthyMinimum < analytics.excellentMinimum
                        && analytics.excellentMinimum <= 100, "Invalid health bands");
        require(analytics.durationRatioCutoffs.size() == 3 && analytics.durationFactors.size() == 4,
                "Duration policy requires three cutoffs and four factors");
        double previous = 0;
        for (Double cutoff : analytics.durationRatioCutoffs) {
            require(cutoff != null && Double.isFinite(cutoff) && cutoff > previous,
                    "Duration cutoffs must be positive and increasing");
            previous = cutoff;
        }
        for (Double factor : analytics.durationFactors) {
            require(factor != null && Double.isFinite(factor) && factor >= 0 && factor <= 1,
                    "Duration factors must be in [0,1]");
        }
        require(analytics.streakPenalty >= 0 && analytics.maximumPenalizedStreak >= 0
                        && Double.isFinite(analytics.regressionPercent) && analytics.regressionPercent >= 0
                        && analytics.regressionMinimumDeltaSeconds >= 0
                        && analytics.longRunningFloorSeconds > 0
                        && Double.isFinite(analytics.longRunningMultiplier) && analytics.longRunningMultiplier > 0
                        && analytics.longRunningScanDelayMs > 0, "Invalid analytics thresholds");
        require(incident.failureThreshold > 0 && incident.maximumNotes > 0
                        && incident.maximumNoteLength > 0, "Invalid incident limits");
        require(rateLimit.authPerMinute > 0 && rateLimit.webhookPerMinute > 0
                        && rateLimit.searchPerMinute > 0 && rateLimit.authenticatedPerMinute > 0
                        && rateLimit.maximumBuckets > 0 && rateLimit.bucketIdleMinutes > 0,
                "Invalid rate limits");
        if (seed.enabled) {
            require(!seed.adminEmail.isBlank() && !seed.userEmail.isBlank()
                            && seed.adminPassword.length() >= 10 && seed.userPassword.length() >= 10,
                    "Enabled seed mode requires both seed emails and passwords of at least ten characters");
            require(seed.adminPassword.getBytes(java.nio.charset.StandardCharsets.UTF_8).length<=72
                    &&seed.userPassword.getBytes(java.nio.charset.StandardCharsets.UTF_8).length<=72,
                    "Seed passwords must not exceed 72 UTF-8 bytes");
        }
    }

    private static void validateKey(String value, String name, boolean exact) {
        require(value != null && !value.isBlank(), name + " is required");
        String lower = value.toLowerCase(Locale.ROOT);
        require(!lower.contains("replace-with") && !lower.contains("change-me")
                        && !lower.contains("placeholder"), name + " must not use the example value");
        byte[] decoded;
        try {
            decoded = Base64.getDecoder().decode(value);
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException(name + " must be standard Base64");
        }
        try {
            require(exact ? decoded.length == 32 : decoded.length >= 32,
                    name + (exact ? " must decode to exactly 32 bytes" : " must decode to at least 32 bytes"));
        } finally {
            Arrays.fill(decoded, (byte) 0);
        }
    }

    private static void validateOrigin(String value) {
        try {
            URI uri = URI.create(value);
            require(("https".equals(uri.getScheme()) || "http".equals(uri.getScheme()))
                            && uri.getHost() != null && uri.getUserInfo() == null
                            && uri.getQuery() == null && uri.getFragment() == null
                            && (uri.getPath() == null || uri.getPath().isEmpty())
                            && !value.contains("*"), "URLs must be explicit HTTP(S) origins without paths");
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException("Invalid configured HTTP(S) origin");
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
