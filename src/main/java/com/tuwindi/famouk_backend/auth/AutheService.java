package com.tuwindi.famouk_backend.auth;

import com.tuwindi.famouk_backend.dto.request.AuthRequest;
import com.tuwindi.famouk_backend.entity.RefreshToken;
import com.tuwindi.famouk_backend.entity.Utilisateur;
import com.tuwindi.famouk_backend.repository.RefreshTokenRepository;
import com.tuwindi.famouk_backend.repository.UtilisateurRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.commons.validator.routines.EmailValidator;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class AutheService {
    private final JwtService jwtService;
    private final UtilisateurRepository utilisateurRepository;
    private final RefreshTokenRepository refreshTokenRepository;

    public TokenPairResponse authenticate(AuthRequest request) {

        Utilisateur user = findUser(request);

        if (!BCrypt.checkpw(request.motDePasse(), user.getMotDePasse())) {
            throw new BadCredentialsException("Identifiant ou mot de passe incorrect");
        }

        String accessToken = jwtService.generateAccessToken(
                user.getId(),
                user.getRole()
        );

        String refreshToken = jwtService.generateRefreshToken(
                user.getId(),
                user.getRole()
        );

        storeRefreshToken(user, refreshToken);

        return new TokenPairResponse(accessToken, refreshToken);
    }

    @Transactional
    public TokenPairResponse refresh(String refreshToken) {

        String hashedToken = hashToken(refreshToken);

        RefreshToken storedToken = refreshTokenRepository
                .findByToken(hashedToken)
                .orElseThrow(() -> new JwtException("Refresh token invalide"));

        if (storedToken.getExpiresAt().isBefore(Instant.now())) {
            throw new JwtException("Refresh token expiré");
        }

        Utilisateur user = storedToken.getUser();

        String newAccessToken = jwtService.generateAccessToken(
                user.getId(),
                user.getRole()
        );

        String newRefreshToken = jwtService.generateRefreshToken(
                user.getId(),
                user.getRole()
        );

        storeRefreshToken(user, newRefreshToken);

        return new TokenPairResponse(newAccessToken, newRefreshToken);
    }

    public String logout(String refreshToken) {
        refreshTokenRepository.deleteByToken(hashToken(refreshToken));
        return refreshToken;
    }

    // ================== HELPERS ==================

    private Utilisateur findUser(AuthRequest request) {
        boolean isEmail = EmailValidator.getInstance().isValid(request.identifiant());

        return isEmail
                ? utilisateurRepository.findByEmail(request.identifiant())
                .orElseThrow(() -> new BadCredentialsException("Identifiant incorrect"))
                : utilisateurRepository.findByTelephone(request.identifiant())
                .orElseThrow(() -> new BadCredentialsException("Identifiant incorrect"));
    }

    private void storeRefreshToken(Utilisateur user, String refreshToken) {
        String hashedToken = hashToken(refreshToken);

        RefreshToken token = refreshTokenRepository
                .findByUser(user)
                .orElse(new RefreshToken());

        token.setUser(user);
        token.setToken(hashedToken);
        token.setExpiresAt(Instant.now().plusSeconds(30L * 24 * 3600));

        refreshTokenRepository.save(token);
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return Base64.getEncoder().encodeToString(
                    digest.digest(token.getBytes())
            );
        } catch (Exception e) {
            throw new RuntimeException("Erreur hash token", e);
        }
    }

    public record TokenPairResponse(String accessToken, String refreshToken) {}
}
