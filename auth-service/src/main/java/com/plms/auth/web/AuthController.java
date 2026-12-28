package com.plms.auth.web;

import com.plms.auth.dto.AuthDtos.*;
import com.plms.auth.service.AuthService;
import com.plms.common.security.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(req));
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }

    @PostMapping("/refresh")
    public TokenResponse refresh(@Valid @RequestBody RefreshRequest req) {
        return authService.refresh(req);
    }

    @PostMapping("/logout")
    public MessageResponse logout() {
        authService.logout(CurrentUser.id());
        return new MessageResponse("Signed out.");
    }

    @PostMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RegisterResponse> createStaff(@Valid @RequestBody CreateUserRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.createStaffUser(req));
    }

    @PostMapping("/password-reset/request")
    public MessageResponse resetRequest(@Valid @RequestBody PasswordResetRequest req) {
        authService.requestPasswordReset(req);
        return new MessageResponse("If the address is registered, reset instructions have been sent.");
    }

    @PostMapping("/password-reset/confirm")
    public MessageResponse resetConfirm(@Valid @RequestBody PasswordResetConfirm req) {
        authService.confirmPasswordReset(req);
        return new MessageResponse("Password updated. Please sign in with your new password.");
    }
}
