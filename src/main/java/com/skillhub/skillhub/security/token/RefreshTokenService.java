package com.skillhub.skillhub.security.token;

import com.skillhub.skillhub.user.UserEntity;
import com.skillhub.skillhub.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    @Value("${jwt.refresh-expiration-ms:604800000}") // default 7d
    private long refreshTokenDurationMs;

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;

    private static final SecureRandom secureRandom = new SecureRandom();

    public record CreatedToken(String plainToken, Instant expiresAt, Long userId) {}

    public CreatedToken createRefreshToken(Long userId, String userAgent, String ip) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        String plain = generateSecureToken();
        String hash = sha256(plain);

        RefreshToken entity = new RefreshToken();
        entity.setUser(user);
        entity.setTokenHash(hash);
        entity.setCreatedAt(Instant.now());
        entity.setExpiresAt(Instant.now().plusMillis(refreshTokenDurationMs));
        entity.setUserAgent(userAgent);
        entity.setIp(ip);
        entity.setRevoked(false);

        refreshTokenRepository.save(entity);
        return new CreatedToken(plain, entity.getExpiresAt(),entity.getId());
    }

    /**
     * Verify, revoke the old token and create a new one (rotation).
     * Returns new plain token.
     */
    @Transactional
    public CreatedToken rotateRefreshToken(String plainToken, String userAgent, String ip) {
        String hash = sha256(plainToken);
        RefreshToken existing = refreshTokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> new IllegalArgumentException("Refresh token not found"));

        if (existing.isRevoked() || existing.getExpiresAt().isBefore(Instant.now())) {
            existing.setRevoked(true);
            refreshTokenRepository.save(existing);
            throw new IllegalStateException("Refresh token expired or revoked");
        }

        existing.setRevoked(true);
        refreshTokenRepository.save(existing);

        CreatedToken created = createRefreshToken(existing.getUser().getId(), userAgent, ip);
        return new CreatedToken(created.plainToken(), created.expiresAt(), existing.getUser().getId());
    }

    @Transactional
    public void revokeAllForUser(Long userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        refreshTokenRepository.deleteByUser(user);
    }

    public Optional<RefreshToken> findByPlainToken(String plainToken) {
        return refreshTokenRepository.findByTokenHash(sha256(plainToken));
    }

    private static String generateSecureToken() {
        byte[] bytes = new byte[48];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String sha256(String plain) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(plain.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(2 * digest.length);
            for (byte b : digest) {
                sb.append(String.format("%02x", b & 0xff));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}

