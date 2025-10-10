package com.skillhub.skillhub.auth;

import com.skillhub.skillhub.security.JwtUtil;
import com.skillhub.skillhub.security.token.RefreshTokenService;
import com.skillhub.skillhub.security.token.dto.LogoutRequest;
import com.skillhub.skillhub.security.token.dto.TokenRefreshRequest;
import com.skillhub.skillhub.user.UserEntity;
import com.skillhub.skillhub.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RefreshTokenService refreshTokenService;
    private final JwtUtil jwtUtil;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request, @RequestHeader(value="User-Agent", required=false) String ua) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        UserEntity user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        String accessToken = jwtUtil.generateToken(user.getId(), user.getEmail(), user.getRole().name());
        var created = refreshTokenService.createRefreshToken(user.getId(), ua, null);

        // NOTE: Consider sending refresh token as HttpOnly cookie (recommended for browser apps).
        return ResponseEntity.ok(Map.of(
                "accessToken", accessToken,
                "refreshToken", created.plainToken(),
                "expiresAt", created.expiresAt().toString()
        ));
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody TokenRefreshRequest req, @RequestHeader(value="User-Agent", required=false) String ua) {
        // rotate and issue new access token + refresh token
        var newRefresh = refreshTokenService.rotateRefreshToken(req.getRefreshToken(), ua, null);

        // find the user by the old token (rotate returned new token, but we need user id)
        var maybe = refreshTokenService.findByPlainToken(newRefresh.plainToken());
        // The rotated flow above returns new token tied to user via the service,
        // but for simplicity we can locate the user by rotating process returned new token's user via a different method,
        // OR, simpler: return both tokens and client uses access token.
        // For brevity in this snippet, we forward the access token by loading user email from DB:
        // (Better approach: have rotateRefreshToken return the user id / entity as well.)
        // We'll lookup user by rotating token via DB (find by hash) — omitted here for brevity.

        // For clarity: let's find user by token hash
        var rtOptional = refreshTokenService.findByPlainToken(newRefresh.plainToken());
        if (rtOptional.isEmpty()) {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid refresh"));
        }
        Long userId = rtOptional.get().getUser().getId();
        UserEntity user = userRepository.findById(userId).orElseThrow();
        String accessToken = jwtUtil.generateToken(user.getId(), user.getEmail(), user.getRole().name());

        return ResponseEntity.ok(Map.of(
                "accessToken", accessToken,
                "refreshToken", newRefresh.plainToken(),
                "expiresAt", newRefresh.expiresAt().toString()
        ));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestBody LogoutRequest req) {
        refreshTokenService.revokeAllForUser(req.getUserId());
        return ResponseEntity.ok(Map.of("message", "Logged out"));
    }
}

