package com.sonan.pithi_booking.service.impl;

import com.sonan.pithi_booking.dto.request.LoginRequest;
import com.sonan.pithi_booking.entity.RefreshToken;
import com.sonan.pithi_booking.entity.Role;
import com.sonan.pithi_booking.entity.User;
import com.sonan.pithi_booking.exception.BusinessException;
import com.sonan.pithi_booking.repository.RefreshTokenRepository;
import com.sonan.pithi_booking.securityConfig.CustomUserPrincipal;
import com.sonan.pithi_booking.securityConfig.JwtUtil;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${jwt.refresh-expiration-days}")
    private long refreshExpirationDays;

    @Transactional
    public void logout(String refreshTokenValue) {
        refreshTokenRepository.deleteByToken(refreshTokenValue);
    }



    @Transactional
    public AuthTokens login(LoginRequest request) {

        Authentication authentication;

        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    )
            );
        } catch (DisabledException e) {
            throw new BusinessException("Email not verified or account disabled");
        } catch (BadCredentialsException e) {
            throw new BusinessException("Invalid username or password");
        }

        CustomUserPrincipal principal =
                (CustomUserPrincipal) authentication.getPrincipal();

        User user = principal.getUser();

        Set<String> roles = user.getRoles()
                .stream()
                .map(Role::getName)
                .collect(Collectors.toSet());
        // Generate tokens
        String accessToken = jwtUtil.generateToken(user.getUsername(), roles);
        String refreshToken = UUID.randomUUID().toString();

        // Remove old refresh tokens
        refreshTokenRepository.deleteByUser(user);

        refreshTokenRepository.save(
                RefreshToken.builder()
                        .token(refreshToken)
                        .expiryDate(LocalDateTime.now().plusDays(refreshExpirationDays))
                        .user(user)
                        .build()
        );
        return AuthTokens.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }


    @Transactional
    public AuthTokens refresh(String refreshTokenValue) {

        RefreshToken existingToken = refreshTokenRepository
                .findByToken(refreshTokenValue)
                .orElseThrow(() ->
                        new BusinessException("Invalid refresh token"));

        if (existingToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            refreshTokenRepository.delete(existingToken);
            throw new BusinessException("Refresh token expired");
        }

        User user = existingToken.getUser();

        if (!user.isEnabled() || user.isDeleted()) {
            throw new BusinessException("User account not active");
        }

        // ROTATION
        refreshTokenRepository.delete(existingToken);

        String newRefreshTokenValue = UUID.randomUUID().toString();

        refreshTokenRepository.save(
                RefreshToken.builder()
                        .token(newRefreshTokenValue)
                        .expiryDate(LocalDateTime.now().plusDays(refreshExpirationDays))
                        .user(user)
                        .build()
        );

        Set<String> roles = user.getRoles()
                .stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        String newAccessToken = jwtUtil.generateToken(user.getUsername(), roles);


        return AuthTokens.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshTokenValue)
                .build();
    }


}



