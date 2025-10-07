package org.code.backend.response;

import lombok.Data;
import org.code.backend.dto.UserDto;

@Data
public class JwtAuthenticationResponse {
    private String message;
    private String token;
    private String refreshToken;

    private UserDto userDto;
}

