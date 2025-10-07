package org.code.backend.utils;

import org.code.backend.model.RefreshToken;
import org.code.backend.model.User;
import org.springframework.security.core.userdetails.UserDetails;

public interface JWTService {
    String generateToken(UserDetails userDetails, Long userId);
    String extractUsername(String token);
    boolean isTokenValid(String accessToken, UserDetails userDetails);
    String generateRefreshToken(User user);
    boolean isRefreshTokenExpired(RefreshToken refreshToken);
}
