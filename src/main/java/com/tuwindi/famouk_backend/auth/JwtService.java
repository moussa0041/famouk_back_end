package com.tuwindi.famouk_backend.auth;


import com.tuwindi.famouk_backend.entity.enums.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@RequiredArgsConstructor
@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;

    private static final long ACCESS_TOKEN_TTL = Duration.ofMinutes(15).toMillis();
    private static final long REFRESH_TOKEN_TTL = Duration.ofDays(7).toMillis(); // 30 jours


    /**
     * ACCESS TOKEN
     */
    public String generateAccessToken(String userId, Role role) {
        return generateToken(
                userId,
                role,
                TokenType.ACCESS,
                ACCESS_TOKEN_TTL
        );
    }

    /**
     * REFRESH TOKEN
     */
    public String generateRefreshToken(String userId, Role role) {
        return generateToken(
                userId,
                role,
                TokenType.REFRESH,
                REFRESH_TOKEN_TTL
        );
    }

    /**
     * Méthode centrale
     */
    private String generateToken(
            String userId,
            Role role,
            TokenType tokenType,
            long ttlSeconds
    ) {
        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("user-service")              // important pour le futur
                .issuedAt(now)
                .expiresAt(now.plusSeconds(ttlSeconds))
                .subject(userId.toString())
                .claim("role", role.name())
                .claim("token_type", tokenType.name())
                .build();

        return jwtEncoder
                .encode(JwtEncoderParameters.from(claims))
                .getTokenValue();
    }

    /**
     * Types de token
     */
    public enum TokenType {
        ACCESS,
        REFRESH
    }
}
