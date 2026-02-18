package com.sonan.pithi_booking.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserUpdateRequest {

    private String fullName;
    private String phone;
    private String address;
    private String profileImageUrl;
}
