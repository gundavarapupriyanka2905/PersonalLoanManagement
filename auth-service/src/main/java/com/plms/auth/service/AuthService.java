package com.plms.auth.service;

import com.plms.auth.domain.PasswordResetToken;
import com.plms.auth.domain.RefreshToken;
import com.plms.auth.domain.User;
import com.plms.auth.dto.AuthDtos.*;
import com.plms.auth.repository.PasswordResetTokenRepository;
import com.plms.auth.repository.RefreshTokenRepository;
import com.plms.auth.repository.UserRepository;
import com.plms.common.exception.BusinessRuleException;
import com.plms.common.exception.DuplicateResourceException;
import com.plms.common.exception.UnauthorizedException;
import com.plms.common.security.Roles;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Set;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final Set<String> STAFF_ROLES = Set.of(
            Roles.LOAN_OFFICER, Roles.CREDIT_ANALYST, Roles.DOCUMENT_VERIFIER,
            Roles.LOAN_APPROVER, Roles.FINANCE_OFFICER, Roles.ADMIN);

    private final UserRepository users;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordResetTokenRepository resetTokens;
    private final PasswordEncoder encoder;
    private final TokenService tokenService;

    public AuthService(UserRepository users, RefreshTokenRepository refreshTokens,
                       PasswordResetTokenRepository resetTokens, PasswordEncoder encoder,
                       TokenService tokenService) {
        this.users = users;
        this.refreshTokens = refreshTokens;
        this.resetTokens = resetTokens;
        this.encoder = encoder;
        this.tokenService = tokenService;
    }

    @Transactional
    public RegisterResponse register(RegisterRequest req) {
        String email = req.email().trim().toLowerCase();
        if (users.existsByEmail(email)) {
            throw new DuplicateResourceException("An account with this email already exists.");
        }
        User user = new User(email, encoder.encode(req.password()), Set.of(Roles.CUSTOMER));
        users.save(user);
        return new RegisterResponse(user.getId(), user.getEmail(), user.getRoles(),
                "Account created. You can now sign in.");
    }

    @Transactional
    public TokenResponse login(LoginRequest req) {
        String email = req.email().trim().toLowerCase();
        User user = users.findByEmail(email).orElse(null);
        if (user == null || !encoder.matches(req.password(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password.");
        }
        if (!"ACTIVE".equals(user.getStatus())) {
            throw new UnauthorizedException("This account is not active.");
        }
        return issueTokens(user);
    }

    @Transactional
    public TokenResponse refresh(RefreshRequest req) {
        String hash = tokenService.hash(req.refreshToken());
        RefreshToken stored = refreshTokens.findByTokenHash(hash)
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token."));
        if (!stored.isActive()) {
            throw new UnauthorizedException("Refresh session is no longer valid.");
        }
        User user = users.findById(stored.getUserId())
                .orElseThrow(() -> new UnauthorizedException("Account not found."));

        stored.setRevokedAt(Instant.now());
        TokenResponse response = issueTokens(user);
        return response;
    }

    @Transactional
    public void logout(String userId) {
        List<RefreshToken> active = refreshTokens.findByUserIdAndRevokedAtIsNull(userId);
        Instant now = Instant.now();
        active.forEach(t -> t.setRevokedAt(now));
    }

    @Transactional
    public RegisterResponse createStaffUser(CreateUserRequest req) {
        String role = req.role().trim().toUpperCase();
        if (!STAFF_ROLES.contains(role)) {
            throw new BusinessRuleException("Unknown or non-assignable role: " + role);
        }
        String email = req.email().trim().toLowerCase();
        if (users.existsByEmail(email)) {
            throw new DuplicateResourceException("An account with this email already exists.");
        }
        User user = new User(email, encoder.encode(req.password()), Set.of(role));
        users.save(user);
        return new RegisterResponse(user.getId(), user.getEmail(), user.getRoles(), "Staff account created.");
    }

    @Transactional
    public void requestPasswordReset(PasswordResetRequest req) {
        String email = req.email().trim().toLowerCase();
        users.findByEmail(email).ifPresent(user -> {
            String raw = tokenService.generateRefreshTokenRaw();
            PasswordResetToken token = new PasswordResetToken(user.getId(), tokenService.hash(raw),
                    Instant.now().plusSeconds(1800));
            resetTokens.save(token);
            // Mock delivery: a real deployment emails the raw token. Never log it in production.
            log.info("Password reset requested for user {} (reset token issued)", user.getId());
        });
        // Neutral response regardless of whether the address exists.
    }

    @Transactional
    public void confirmPasswordReset(PasswordResetConfirm req) {
        PasswordResetToken token = resetTokens.findByTokenHash(tokenService.hash(req.token()))
                .orElseThrow(() -> new BusinessRuleException("Invalid or expired reset token."));
        if (!token.isUsable()) {
            throw new BusinessRuleException("Invalid or expired reset token.");
        }
        User user = users.findById(token.getUserId())
                .orElseThrow(() -> new BusinessRuleException("Invalid or expired reset token."));
        user.setPasswordHash(encoder.encode(req.newPassword()));
        token.setUsedAt(Instant.now());
        // Invalidate existing refresh sessions after a password change.
        logout(user.getId());
    }

    private TokenResponse issueTokens(User user) {
        String access = tokenService.createAccessToken(user);
        String rawRefresh = tokenService.generateRefreshTokenRaw();
        RefreshToken refresh = new RefreshToken(user.getId(), tokenService.hash(rawRefresh),
                Instant.now().plusSeconds(tokenService.refreshTtl()));
        refreshTokens.save(refresh);
        return new TokenResponse(access, rawRefresh, "Bearer", tokenService.accessTtl(),
                user.getId(), user.getEmail(), List.copyOf(user.getRoles()));
    }
}
