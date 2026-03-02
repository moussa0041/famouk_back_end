package com.tuwindi.famouk_backend.repository;

import com.tuwindi.famouk_backend.entity.RefreshToken;
import com.tuwindi.famouk_backend.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByUserIdAndToken(Long userId, String token);
    Optional<RefreshToken> findByUserId(Long id);
    Optional<RefreshToken> findByToken(String refreshToken);
    Optional <RefreshToken> findByUser(Utilisateur user);
    void deleteByToken(String s);
}
