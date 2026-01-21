package com.example.basemodel.dto.auth;

import java.util.Set;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class LoginResponse {
    private final String accessToken;
    private final String refreshToken;
    private final long expiresIn;
    private final String tokenType;
    private final Set<String> permissions;
}

