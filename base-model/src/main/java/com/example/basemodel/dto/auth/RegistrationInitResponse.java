package com.example.basemodel.dto.auth;

import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class RegistrationInitResponse {
    String verificationId;
    Instant expiresAt;
}
