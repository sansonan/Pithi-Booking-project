package com.sonan.pithi_booking.controller;

import com.sonan.pithi_booking.dto.request.LoginRequest;
import com.sonan.pithi_booking.dto.request.UserRegisterRequest;
import com.sonan.pithi_booking.service.impl.AuthTokens;
import com.sonan.pithi_booking.dto.response.LoginResponse;
import com.sonan.pithi_booking.dto.response.UserResponse;
import com.sonan.pithi_booking.service.UserService;
import com.sonan.pithi_booking.service.impl.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;


@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    boolean isProduction = true;
    boolean isDevelopment = false;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @RequestBody LoginRequest request,
            HttpServletResponse response) {

        AuthTokens tokens = authService.login(request);

        ResponseCookie cookie = ResponseCookie.from(
                        "refreshToken",
                        tokens.getRefreshToken())
                .httpOnly(isDevelopment)
                .secure(true)
                .path("/api/auth")
                .maxAge(Duration.ofDays(7))
                .sameSite("Strict")
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        return ResponseEntity.ok(
                new LoginResponse(
                        tokens.getAccessToken(),
                        "Bearer"
                )
        );
    }


    // ===============================
    // REGISTER
    // ===============================
    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(
            @Valid @RequestBody UserRegisterRequest request) {

        UserResponse response = userService.register(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/verify")
    public ResponseEntity<String> verify(@RequestParam String token) {
        userService.verifyEmail(token);

        return ResponseEntity.ok("Email verified successfully");
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(
            @CookieValue("refreshToken") String refreshToken,
            HttpServletResponse response) {

        AuthTokens tokens = authService.refresh(refreshToken);

        // rotate cookie
        ResponseCookie cookie = ResponseCookie.from(
                        "refreshToken",
                        tokens.getRefreshToken())
                .httpOnly(true)
                .secure(true)
                .path("/api/auth")
                .maxAge(Duration.ofDays(7))
                .sameSite("Strict")
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        return ResponseEntity.ok(
                new LoginResponse(
                        tokens.getAccessToken(),
                        "Bearer"
                )
        );
    }


    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(value = "refreshToken", required = false) String refreshToken,
            HttpServletResponse response) {



        if (refreshToken != null) {
            authService.logout(refreshToken);
        }


        // Remove cookie
        ResponseCookie cookie = ResponseCookie.from("refreshToken", "")
                .httpOnly(true)
                .secure(isDevelopment)
                .path("/api/auth")
                .maxAge(0)
                .sameSite("Strict")
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        return ResponseEntity.noContent().build();
    }






}
