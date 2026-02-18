package com.sonan.pithi_booking.service.impl;

import com.sonan.pithi_booking.entity.User;
import com.sonan.pithi_booking.repository.UserRepository;
import com.sonan.pithi_booking.securityConfig.CustomUserPrincipal;
import lombok.RequiredArgsConstructor;

import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        User user = userRepository.findByUsernameWithRoles(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));

        return new CustomUserPrincipal(user);
    }


}
