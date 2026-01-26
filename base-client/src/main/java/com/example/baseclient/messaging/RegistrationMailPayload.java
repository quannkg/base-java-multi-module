package com.example.baseclient.messaging;

import java.time.Instant;

public record RegistrationMailPayload(
    String email,
    String username,
    String fullName,
    String otp,
    Instant expiresAt
) {
}
