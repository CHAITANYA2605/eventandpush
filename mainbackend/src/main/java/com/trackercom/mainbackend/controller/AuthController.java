package com.trackercom.mainbackend.controller;

import com.trackercom.mainbackend.dto.*;
import com.trackercom.mainbackend.config.JwtAuthFilter;
import com.trackercom.mainbackend.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/signup")
    public ApiResponse<LoginChallengeResponse> signup(@RequestBody @Valid AuthSignupRequest request) {
        return ApiResponse.<LoginChallengeResponse>builder()
                .status("SUCCESS")
                .message("Account created. Verify authenticator to finish login.")
                .data(authService.signup(request))
                .build();
    }

    @PostMapping("/login")
    public ApiResponse<LoginChallengeResponse> login(@RequestBody @Valid LoginRequest request) {
        return ApiResponse.<LoginChallengeResponse>builder()
                .status("SUCCESS")
                .message("Password accepted. Verify authenticator code.")
                .data(authService.login(request))
                .build();
    }

    @PostMapping("/totp/verify")
    public ApiResponse<AuthSessionResponse> verifyTotp(@RequestBody @Valid VerifyTotpRequest request) {
        return ApiResponse.<AuthSessionResponse>builder()
                .status("SUCCESS")
                .message("Login complete")
                .data(authService.verifyTotp(request))
                .build();
    }

    @GetMapping("/me")
    public ApiResponse<AuthSessionResponse> me(HttpServletRequest request) {
        AuthPrincipal principal = (AuthPrincipal) request.getAttribute(JwtAuthFilter.PRINCIPAL_ATTRIBUTE);
        return ApiResponse.<AuthSessionResponse>builder()
                .status("SUCCESS")
                .message("Session loaded")
                .data(authService.currentSession(principal))
                .build();
    }
}
