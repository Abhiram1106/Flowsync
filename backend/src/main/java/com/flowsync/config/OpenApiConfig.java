package com.flowsync.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class OpenApiConfig {
    @Bean
    public OpenAPI flowSyncOpenApi(@Value("${info.app.version}") String version) {
        return new OpenAPI().info(new Info().title("FlowSync API").version(version)
                .description("CI/CD monitoring API. Only implemented endpoints are listed."))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT"))
                        .addSecuritySchemes("refreshCookie", new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY).in(SecurityScheme.In.COOKIE)
                                .name("__Secure-flowsync-refresh"))
                        .addSecuritySchemes("githubSignature", new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY).in(SecurityScheme.In.HEADER)
                                .name("X-Hub-Signature-256"))
                        .addSecuritySchemes("ingestToken", new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY).in(SecurityScheme.In.HEADER)
                                .name("X-FlowSync-Token")));
    }

    @Bean
    public GroupedOpenApi publicApi() {
        return GroupedOpenApi.builder().group("public")
                .pathsToMatch("/api/health", "/api/auth/register", "/api/auth/login", "/api/auth/refresh").build();
    }

    @Bean
    public GroupedOpenApi authenticatedApi() {
        return GroupedOpenApi.builder().group("authenticated").pathsToMatch("/api/**")
                .pathsToExclude("/api/health", "/api/auth/register", "/api/auth/login", "/api/auth/refresh",
                        "/api/admin/**", "/api/audit-logs", "/api/webhooks/github/actions", "/api/webhooks/ingest")
                .build();
    }

    @Bean
    public GroupedOpenApi adminApi() {
        return GroupedOpenApi.builder().group("admin").pathsToMatch("/api/admin/**", "/api/audit-logs").build();
    }

    @Bean
    public GroupedOpenApi webhookApi() {
        return GroupedOpenApi.builder().group("webhook")
                .pathsToMatch("/api/webhooks/github/actions", "/api/webhooks/ingest").build();
    }
}
