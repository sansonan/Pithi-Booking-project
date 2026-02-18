package com.sonan.pithi_booking.service.util;

import com.sonan.pithi_booking.dto.request.UserRegisterRequest;
import com.sonan.pithi_booking.dto.response.UserResponse;
import com.sonan.pithi_booking.entity.User;
import org.mapstruct.Mapper;

import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface UserMapper {

    // Request → Entity
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true) // handled in service
    @Mapping(target = "enabled", ignore = true)
    @Mapping(target = "accountNonLocked", ignore = true)
    @Mapping(target = "accountNonExpired", ignore = true)
    @Mapping(target = "credentialsNonExpired", ignore = true)
    User toEntity(UserRegisterRequest request);

    // Entity → Response
    UserResponse toResponse(User user);
}
