package com.example.expenseapi.repository;

import com.example.expenseapi.entity.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserSessionRepository extends JpaRepository<UserSession, Long> {
    @Query("SELECT s FROM UserSession s JOIN FETCH s.user WHERE s.tokenHash = :tokenHash")
    Optional<UserSession> findByTokenHash(@Param("tokenHash") String tokenHash);
    List<UserSession> findByUserIdOrderByCreatedAtDesc(Long userId);
    Optional<UserSession> findByIdAndUserId(Long id, Long userId);

    @Modifying
    @Query("DELETE FROM UserSession s WHERE s.user.id = :userId")
    void deleteAllByUserId(@Param("userId") Long userId);

    @Modifying
    @Query("DELETE FROM UserSession s WHERE s.user.id = :userId AND s.tokenHash <> :keepHash")
    void deleteOtherSessions(@Param("userId") Long userId, @Param("keepHash") String keepHash);

    @Modifying
    @Query("DELETE FROM UserSession s WHERE s.expiresAt < :now")
    void deleteExpired(@Param("now") LocalDateTime now);
}
