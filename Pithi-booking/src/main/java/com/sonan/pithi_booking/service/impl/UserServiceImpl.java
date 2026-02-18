package com.sonan.pithi_booking.service.impl;

import com.sonan.pithi_booking.dto.request.UserRegisterRequest;
import com.sonan.pithi_booking.dto.request.UserUpdateRequest;
import com.sonan.pithi_booking.dto.response.PageResponse;
import com.sonan.pithi_booking.dto.response.UserResponse;
import com.sonan.pithi_booking.entity.Role;
import com.sonan.pithi_booking.entity.User;
import com.sonan.pithi_booking.exception.BusinessException;
import com.sonan.pithi_booking.exception.ResourceNotFoundException;
import com.sonan.pithi_booking.repository.RoleRepository;
import com.sonan.pithi_booking.repository.UserRepository;
import com.sonan.pithi_booking.service.UserService;
import com.sonan.pithi_booking.service.util.UserMapper;
import com.sonan.pithi_booking.service.util.spec.UserSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final RoleRepository roleRepository;

    // ===============================
    // REGISTER
    // ===============================
    @Override
    public UserResponse register(UserRegisterRequest request) {
        String token = UUID.randomUUID().toString();

        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new BusinessException("Default role not configured"));

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BusinessException("Passwords do not match");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email already exists");
        }

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException("Username already exists");
        }

        User user = userMapper.toEntity(request);


        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEnabled(true);
        user.setAccountNonLocked(true);
        user.setAccountNonExpired(true);
        user.setCredentialsNonExpired(true);
        user.setRoles(Set.of(userRole));
        user.setVerificationToken(token);
        user.setVerificationTokenExpiry(LocalDateTime.now().plusHours(24));
        user.setEmailVerified(false);


        try {
            userRepository.save(user);
        } catch (Exception ex) {
            throw new BusinessException("User registration failed");
        }

        System.out.println("Verification Token: " + token);

        return userMapper.toResponse(user);
    }

    // ===============================
    // GET BY ID
    // ===============================
    @Override
    @Transactional(readOnly = true)
    public UserResponse getById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with id: " + id));

        return userMapper.toResponse(user);
    }

    // ===============================
    // UPDATE
    // ===============================
    @Override
    public UserResponse update(Long id, UserUpdateRequest request) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with id: " + id));

        user.setFullName(request.getFullName());
        user.setPhone(request.getPhone());
        user.setAddress(request.getAddress());
        user.setProfileImageUrl(request.getProfileImageUrl());

        userRepository.save(user);

        return userMapper.toResponse(user);
    }

    // ===============================
    // DELETE (Soft Delete Recommended)
    // ===============================
    @Override
    @Transactional
    public void delete(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with id: " + id));

        if (user.isDeleted()) {
            throw new BusinessException("User already deleted");
        }

        user.setDeleted(true);
        user.setEnabled(false);
    }



    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getUsers(
            int page,
            int size,
            String username,
            String email,
            Boolean enabled) {

        Pageable pageable = PageRequest.of(page, size);

        Specification<User> spec = Specification
                .where(UserSpecification.hasUsername(username))
                .and(UserSpecification.hasEmail(email))
                .and(UserSpecification.isEnabled(enabled));

        Page<User> userPage = userRepository.findAll(spec, pageable);

        List<UserResponse> content =
                userPage.getContent()
                        .stream()
                        .map(userMapper::toResponse)
                        .toList();

        return PageResponse.<UserResponse>builder()
                .content(content)
                .page(userPage.getNumber())
                .size(userPage.getSize())
                .totalElements(userPage.getTotalElements())
                .totalPages(userPage.getTotalPages())
                .last(userPage.isLast())
                .build();
    }

    @Transactional
    @Override
    public void  verifyEmail(String token) {
        User user = userRepository.findByVerificationToken(token)
                .orElseThrow(() ->
                        new BusinessException("Invalid verification token"));

        if (user.isEmailVerified()) {
            throw new BusinessException("Email already verified");
        }

        if (user.getVerificationTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new BusinessException("Verification token expired");
        }

        user.setEmailVerified(true);
        user.setVerificationToken(null);
        user.setVerificationTokenExpiry(null);
    }


}

