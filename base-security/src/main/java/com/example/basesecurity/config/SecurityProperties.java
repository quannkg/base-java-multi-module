package com.example.basesecurity.config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.security")
public class SecurityProperties {

    private static final List<String> DEFAULTS = Arrays.asList(
        "/actuator/health",
        "/actuator/info",
        "/swagger-ui/**",
        "/v3/api-docs/**"
    );

    private final List<String> permitAll = new ArrayList<>();

    public List<String> getPermitAll() {
        List<String> combined = new ArrayList<>(DEFAULTS);
        combined.addAll(permitAll);
        return combined;
    }

    public void setPermitAll(List<String> additional) {
        this.permitAll.clear();
        if (additional != null) {
            this.permitAll.addAll(additional);
        }
    }
}
