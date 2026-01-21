package com.example.baseclient.service.impl;

import com.example.basemodel.dto.auth.LoginRequest;
import com.example.basemodel.dto.auth.LoginResponse;
import com.example.basemodel.dto.auth.LogoutRequest;
import com.example.basemodel.dto.auth.RefreshTokenRequest;

public interface AuthServiceImpl {
    LoginResponse login(LoginRequest request);
    LoginResponse refresh(RefreshTokenRequest request);
    void logout(LogoutRequest request);
}
