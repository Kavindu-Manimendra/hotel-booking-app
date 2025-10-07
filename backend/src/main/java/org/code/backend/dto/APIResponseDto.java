package org.code.backend.dto;

import lombok.Data;

@Data
public class APIResponseDto {
    private String message;
    private Object data;
}
