package com.flowsync;

import com.flowsync.config.FlowSyncProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
@EnableConfigurationProperties(FlowSyncProperties.class)
@EnableScheduling
public class FlowSyncApplication {
    public static void main(String[] args) {
        SpringApplication.run(FlowSyncApplication.class, args);
    }
}
