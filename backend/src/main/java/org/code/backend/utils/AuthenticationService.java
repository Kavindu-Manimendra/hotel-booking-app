package org.code.backend.utils;

import org.code.backend.dto.NewTokenRequest;
import org.code.backend.dto.SignUpRequest;
import org.code.backend.request.LoginRequest;
import org.code.backend.response.JwtAuthenticationResponse;

public interface AuthenticationService {
    JwtAuthenticationResponse signup(SignUpRequest signUpRequest);
    JwtAuthenticationResponse signin(LoginRequest request);
    JwtAuthenticationResponse genarateNewTokenUsingRefreshToken(NewTokenRequest newTokenRequest) throws Exception;
    void logout(String refreshToken);
}
