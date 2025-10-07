package org.code.backend.dto;

import lombok.Data;

@Data
public class UserUpdateRequestDto {
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private String confirmPassword;
}
