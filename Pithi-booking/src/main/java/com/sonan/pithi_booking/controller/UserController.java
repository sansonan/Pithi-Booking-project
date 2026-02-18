package com.sonan.pithi_booking.controller;

import com.sonan.pithi_booking.dto.request.UserUpdateRequest;
import com.sonan.pithi_booking.dto.response.PageResponse;
import com.sonan.pithi_booking.dto.response.UserResponse;
import com.sonan.pithi_booking.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;


    // ===============================
    // GET USER BY ID
    // GET PROFILE (self or admin)
    // ===============================
    @PreAuthorize("hasRole('ADMIN') or #id == authentication.principal.id")
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getById(@PathVariable Long id) {

        UserResponse response = userService.getById(id);

        return ResponseEntity.ok(response);
    }

    // ===============================
    // UPDATE USER / UPDATE PROFILE
    // ===============================
    @PreAuthorize("hasRole('ADMIN') or #id == authentication.principal.id")
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequest request) {

        UserResponse response = userService.update(id, request);

        return ResponseEntity.ok(response);
    }

    // ===============================
    // DELETE USER (Soft Disable) ADMIN ONLY
    // ===============================
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {

        userService.delete(id);

        return ResponseEntity.noContent().build();
    }

    // ADMIN LIST USERS
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<PageResponse<UserResponse>> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) Boolean enabled
    ) {

        PageResponse<UserResponse> users =
                userService.getUsers(page, size, username, email, enabled);

        return ResponseEntity.ok(users);
    }

}
