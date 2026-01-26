package com.example.baseclient.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.registration")
public class RegistrationProperties {

    /**
     * OTP time-to-live.
     */
    private Duration otpTtl = Duration.ofMinutes(10);

    /**
     * Maximum number of wrong attempts before invalidation.
     */
    private int maxAttempts = 5;

    public Duration getOtpTtl() {
        return otpTtl;
    }

    public void setOtpTtl(Duration otpTtl) {
        this.otpTtl = otpTtl;
    }

    public int getMaxAttempts() {
        return maxAttempts;
    }

    public void setMaxAttempts(int maxAttempts) {
        this.maxAttempts = maxAttempts;
    }
}
