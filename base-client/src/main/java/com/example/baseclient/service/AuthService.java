package com.example.baseclient.service;

import com.example.baseclient.config.RegistrationProperties;
import com.example.baseclient.messaging.RegistrationMailPayload;
import com.example.baseclient.service.impl.AuthServiceImpl;
import com.example.basemodel.domain.entity.RefreshToken;
import com.example.basemodel.domain.entity.User;
import com.example.basemodel.domain.entity.UserRegistrationOtp;
import com.example.basemodel.domain.enums.RegistrationOtpStatus;
import com.example.basemodel.domain.enums.RoleType;
import com.example.basemodel.dto.auth.LoginRequest;
import com.example.basemodel.dto.auth.LoginResponse;
import com.example.basemodel.dto.auth.LogoutRequest;
import com.example.basemodel.dto.auth.RefreshTokenRequest;
import com.example.basemodel.dto.auth.RegisterConfirmRequest;
import com.example.basemodel.dto.auth.RegisterRequest;
import com.example.basemodel.dto.auth.RegistrationInitResponse;
import com.example.basemodel.exception.BusinessException;
import com.example.basemodel.exception.ErrorCode;
import com.example.basemodel.exception.NotFoundException;
import com.example.basemodel.repository.RefreshTokenRepository;
import com.example.basemodel.repository.UserRegistrationOtpRepository;
import com.example.basemodel.repository.UserRepository;
import com.example.baserabbit.service.EventPublisher;
import com.example.basesecurity.context.UserPrincipal;
import com.example.basesecurity.jwt.JwtTokenProvider;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class AuthService implements AuthServiceImpl {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final UserRegistrationOtpRepository registrationOtpRepository;
    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final EventPublisher eventPublisher;
    private final RegistrationProperties registrationProperties;

    public AuthService(AuthenticationManager authenticationManager,
                       JwtTokenProvider jwtTokenProvider,
                       RefreshTokenRepository refreshTokenRepository,
                       UserRepository userRepository,
                       UserRegistrationOtpRepository registrationOtpRepository,
                       UserDetailsService userDetailsService,
                       PasswordEncoder passwordEncoder,
                       EventPublisher eventPublisher,
                       RegistrationProperties registrationProperties) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.refreshTokenRepository = refreshTokenRepository;
        this.userRepository = userRepository;
        this.registrationOtpRepository = registrationOtpRepository;
        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
        this.eventPublisher = eventPublisher;
        this.registrationProperties = registrationProperties;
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

    @Override
    @Transactional
    public RegistrationInitResponse register(RegisterRequest request) {
        cleanupExpiredOtps();
        validateRegistration(request);
        String verificationId = UUID.randomUUID().toString();
        String otp = generateOtp();
        Instant expiresAt = Instant.now().plus(registrationProperties.getOtpTtl());
        UserRegistrationOtp otpEntity = UserRegistrationOtp.builder()
            .verificationId(verificationId)
            .username(request.getUsername().trim())
            .email(request.getEmail().trim())
            .fullName(StringUtils.hasText(request.getFullName()) ? request.getFullName().trim() : null)
            .passwordHash(passwordEncoder.encode(request.getPassword()))
            .otpCode(otp)
            .status(RegistrationOtpStatus.PENDING)
            .maxAttempts(registrationProperties.getMaxAttempts())
            .expiresAt(expiresAt)
            .build();
        registrationOtpRepository.save(otpEntity);

        RegistrationMailPayload payload = new RegistrationMailPayload(
            otpEntity.getEmail(),
            otpEntity.getUsername(),
            otpEntity.getFullName(),
            otp,
            expiresAt);
        eventPublisher.publish(payload);

        return RegistrationInitResponse.builder()
            .verificationId(verificationId)
            .expiresAt(expiresAt)
            .build();
    }

    @Override
    @Transactional
    public LoginResponse confirmRegistration(RegisterConfirmRequest request) {
        UserRegistrationOtp otp = registrationOtpRepository
            .findByVerificationIdAndStatus(request.getVerificationId(), RegistrationOtpStatus.PENDING)
            .orElseThrow(() -> new BusinessException(ErrorCode.BAD_REQUEST, "OTP không hợp lệ hoặc đã được sử dụng"));

        if (otp.getExpiresAt().isBefore(Instant.now())) {
            otp.setStatus(RegistrationOtpStatus.EXPIRED);
            registrationOtpRepository.save(otp);
            throw new BusinessException(ErrorCode.BAD_REQUEST, "OTP đã hết hạn");
        }

        if (otp.getAttempts() >= otp.getMaxAttempts()) {
            otp.setStatus(RegistrationOtpStatus.EXPIRED);
            registrationOtpRepository.save(otp);
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Bạn đã nhập sai quá số lần cho phép");
        }

        if (!otp.getOtpCode().equals(request.getOtp())) {
            otp.setAttempts(otp.getAttempts() + 1);
            if (otp.getAttempts() >= otp.getMaxAttempts()) {
                otp.setStatus(RegistrationOtpStatus.EXPIRED);
            }
            registrationOtpRepository.save(otp);
            throw new BusinessException(ErrorCode.BAD_REQUEST, "OTP không chính xác");
        }

        ensureUserStillAvailable(otp.getUsername(), otp.getEmail());

        User user = User.builder()
            .username(otp.getUsername())
            .email(otp.getEmail())
            .fullName(otp.getFullName())
            .password(otp.getPasswordHash())
            .role(RoleType.USER)
            .status("ACTIVE")
            .build();
        userRepository.save(user);

        otp.setStatus(RegistrationOtpStatus.VERIFIED);
        registrationOtpRepository.save(otp);

        UserPrincipal principal = (UserPrincipal) userDetailsService.loadUserByUsername(user.getUsername());
        return issueTokens(principal);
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

    private void validateRegistration(RegisterRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Mật khẩu xác nhận không khớp");
        }
        String username = request.getUsername().trim();
        String email = request.getEmail().trim();
        ensureUserStillAvailable(username, email);
        if (registrationOtpRepository.existsByUsernameAndStatus(username, RegistrationOtpStatus.PENDING)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Username đang chờ xác nhận OTP");
        }
        if (registrationOtpRepository.existsByEmailAndStatus(email, RegistrationOtpStatus.PENDING)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Email đang chờ xác nhận OTP");
        }
    }

    private void ensureUserStillAvailable(String username, String email) {
        if (userRepository.existsByUsername(username)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Username đã tồn tại");
        }
        if (userRepository.existsByEmail(email)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Email đã được sử dụng");
        }
    }

    private void cleanupExpiredOtps() {
        registrationOtpRepository.deleteExpired(Instant.now());
    }

    private String generateOtp() {
        int value = ThreadLocalRandom.current().nextInt(100_000, 1_000_000);
        return String.format("%06d", value);
    }
}
