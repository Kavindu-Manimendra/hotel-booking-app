package org.code.backend.dto;

import lombok.Data;

@Data
public class NewTokenRequest {
    private String refreshToken;
}
