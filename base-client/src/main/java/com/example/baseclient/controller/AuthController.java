package com.example.baseclient.controller;

import com.example.baseclient.service.impl.AuthServiceImpl;
import com.example.basemodel.dto.auth.LoginRequest;
import com.example.basemodel.dto.auth.LoginResponse;
import com.example.basemodel.dto.auth.LogoutRequest;
import com.example.basemodel.dto.auth.RefreshTokenRequest;
import com.example.basemodel.dto.auth.RegisterConfirmRequest;
import com.example.basemodel.dto.auth.RegisterRequest;
import com.example.basemodel.dto.auth.RegistrationInitResponse;
import com.example.basemodel.dto.common.ApiResponse;
import com.example.basesecurity.context.TraceIdHolder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication")
public class AuthController {

    private final AuthServiceImpl authService;

    public AuthController(AuthServiceImpl authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "Login with username/password")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success(authService.login(request), TraceIdHolder.getTraceId());
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token")
    public ApiResponse<LoginResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ApiResponse.success(authService.refresh(request), TraceIdHolder.getTraceId());
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout and revoke refresh token")
    public ApiResponse<Void> logout(@Valid @RequestBody LogoutRequest request) {
        authService.logout(request);
        return ApiResponse.success(TraceIdHolder.getTraceId());
    }

    @PostMapping("/register/init")
    @Operation(summary = "Bắt đầu đăng ký, sinh OTP và gửi qua email")
    public ApiResponse<RegistrationInitResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.success(authService.register(request), TraceIdHolder.getTraceId());
    }

    @PostMapping("/register/confirm")
    @Operation(summary = "Xác nhận OTP đăng ký và nhận token")
    public ApiResponse<LoginResponse> confirm(@Valid @RequestBody RegisterConfirmRequest request) {
        return ApiResponse.success(authService.confirmRegistration(request), TraceIdHolder.getTraceId());
    }
}
