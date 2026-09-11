package com.flowsync.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.util.TimeZone;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class JacksonConfig implements org.springframework.web.servlet.config.annotation.WebMvcConfigurer {
    @Override public void addFormatters(org.springframework.format.FormatterRegistry registry) {
        registry.addConverter(String.class,com.flowsync.pipeline.Pipeline.Environment.class,
                com.flowsync.pipeline.Pipeline.Environment::fromWire);
    }
    @Bean
    public Jackson2ObjectMapperBuilderCustomizer jsonPolicy() {
        return builder -> builder.modulesToInstall(new JavaTimeModule())
                .timeZone(TimeZone.getTimeZone("UTC"))
                .featuresToDisable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS,
                        MapperFeature.ALLOW_COERCION_OF_SCALARS)
                .featuresToEnable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,
                        DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES,
                        DeserializationFeature.FAIL_ON_NUMBERS_FOR_ENUMS,
                        DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
    }
}
