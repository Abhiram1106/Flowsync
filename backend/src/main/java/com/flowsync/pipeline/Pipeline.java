package com.flowsync.pipeline;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.flowsync.common.BaseDocument;
import java.util.Locale;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter @Setter
@Document("pipelines")
public class Pipeline extends BaseDocument {
    private String projectId;
    private String name;
    private Provider provider = Provider.GITHUB_ACTIONS;
    private String repositoryOwner;
    private String repositoryName;
    private String workflowName;
    private Environment environment;
    @JsonIgnore private String webhookSecretEncrypted;
    private String webhookSecretLast4;
    @JsonIgnore private String ingestTokenHash;
    private boolean isActive = true;

    public enum Provider { GITHUB_ACTIONS }
    public enum Environment {
        DEVELOPMENT, STAGING, PRODUCTION;

        @JsonCreator
        public static Environment fromWire(String value) {
            if (value == null) { return null; }
            return switch (value.toUpperCase(Locale.ROOT)) {
                case "DEV", "DEVELOPMENT" -> DEVELOPMENT;
                case "STAGING" -> STAGING;
                case "PROD", "PRODUCTION" -> PRODUCTION;
                default -> throw new IllegalArgumentException("Unsupported environment");
            };
        }
    }
}
