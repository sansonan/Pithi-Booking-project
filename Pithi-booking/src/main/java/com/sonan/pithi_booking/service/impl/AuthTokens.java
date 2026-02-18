package com.sonan.pithi_booking.service.impl;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AuthTokens {
    private String accessToken;
    private String refreshToken;
}
