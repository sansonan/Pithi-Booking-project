package com.sonan.pithi_booking.service;

import com.sonan.pithi_booking.dto.request.UserRegisterRequest;
import com.sonan.pithi_booking.dto.request.UserUpdateRequest;
import com.sonan.pithi_booking.dto.response.PageResponse;
import com.sonan.pithi_booking.dto.response.UserResponse;
import com.sonan.pithi_booking.entity.User;
import org.springframework.data.domain.Page;


import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface UserService {

    UserResponse register(UserRegisterRequest request);

    UserResponse getById(Long id);

    UserResponse update(Long id, UserUpdateRequest request);

    void delete(Long id);
    PageResponse<UserResponse> getUsers(
            int page,
            int size,
            String username,
            String email,
            Boolean enabled
    );

    void  verifyEmail(String token);


}
