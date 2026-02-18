package com.sonan.pithi_booking.repository;

import com.sonan.pithi_booking.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    Optional<User> findByUsername(String username);
    @Query("""
       SELECT u FROM User u
       LEFT JOIN FETCH u.roles
       WHERE u.email = :email
       """)
    Optional<User> findByEmail(@Param("email") String email);

    @Query("""
    SELECT u FROM User u
    LEFT JOIN FETCH u.roles
    WHERE u.username = :username
""")
    Optional<User> findByUsernameWithRoles(String username);

    Optional<User> findByIdAndDeletedFalse(Long id);
    Optional<User> findByVerificationToken(String token);

}

