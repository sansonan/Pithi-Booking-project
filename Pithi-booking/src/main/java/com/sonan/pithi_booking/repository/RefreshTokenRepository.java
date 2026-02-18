package com.sonan.pithi_booking.repository;

import com.sonan.pithi_booking.entity.RefreshToken;
import com.sonan.pithi_booking.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByToken(String token);

    void deleteByUser(User user);

    void deleteByToken(String token);

    boolean existsByToken(String token);
}
