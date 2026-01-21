package com.example.baseclient.service;

import com.example.baseclient.service.impl.AuthServiceImpl;
import com.example.basemodel.domain.entity.RefreshToken;
import com.example.basemodel.dto.auth.LoginRequest;
import com.example.basemodel.dto.auth.LoginResponse;
import com.example.basemodel.dto.auth.LogoutRequest;
import com.example.basemodel.dto.auth.RefreshTokenRequest;
import com.example.basemodel.exception.BusinessException;
import com.example.basemodel.exception.ErrorCode;
import com.example.basemodel.exception.NotFoundException;
import com.example.basemodel.repository.RefreshTokenRepository;
import com.example.basemodel.repository.UserRepository;
import com.example.basesecurity.context.UserPrincipal;
import com.example.basesecurity.jwt.JwtTokenProvider;
import java.time.Instant;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService implements AuthServiceImpl {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final UserDetailsService userDetailsService;

    public AuthService(AuthenticationManager authenticationManager,
                       JwtTokenProvider jwtTokenProvider,
                       RefreshTokenRepository refreshTokenRepository,
                       UserRepository userRepository,
                       UserDetailsService userDetailsService) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.refreshTokenRepository = refreshTokenRepository;
        this.userRepository = userRepository;
        this.userDetailsService = userDetailsService;
    }

    @Override
    @Transactional
    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        return issueTokens(principal);
    }

    @Override
    @Transactional
    public LoginResponse refresh(RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(request.getRefreshToken())
            .orElseThrow(() -> new BusinessException(ErrorCode.TOKEN_INVALID, "Refresh token invalid"));
        if (refreshToken.isRevoked() || refreshToken.getExpiresAt().isBefore(Instant.now())) {
            throw new BusinessException(ErrorCode.TOKEN_EXPIRED, "Refresh token expired");
        }
        UserPrincipal principal = (UserPrincipal) userDetailsService.loadUserByUsername(refreshToken.getUser().getUsername());
        refreshTokenRepository.delete(refreshToken);
        return issueTokens(principal);
    }

    @Override
    @Transactional
    public void logout(LogoutRequest request) {
        refreshTokenRepository.findByToken(request.getRefreshToken())
            .ifPresent(token -> {
                token.setRevoked(true);
                refreshTokenRepository.save(token);
            });
    }

    private LoginResponse issueTokens(UserPrincipal principal) {
        String accessToken = jwtTokenProvider.generateAccessToken(principal);
        String refreshToken = jwtTokenProvider.generateRefreshToken(principal);
        Instant accessExpiry = jwtTokenProvider.getExpiration(accessToken);
        RefreshToken entity = RefreshToken.builder()
            .user(userRepository.findById(principal.getUserId()).orElseThrow(() -> new NotFoundException("User not found")))
            .token(refreshToken)
            .expiresAt(jwtTokenProvider.getExpiration(refreshToken))
            .revoked(false)
            .createdAt(Instant.now())
            .build();
        refreshTokenRepository.save(entity);
        return LoginResponse.builder()
            .accessToken(accessToken)
            .refreshToken(refreshToken)
            .tokenType("Bearer")
            .expiresIn(accessExpiry.getEpochSecond() - Instant.now().getEpochSecond())
            .permissions(principal.getPermissions())
            .build();
    }
}
