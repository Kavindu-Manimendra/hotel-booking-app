package org.code.backend.service;

import org.code.backend.dto.UserDto;
import org.code.backend.dto.UserUpdateRequestDto;
import org.code.backend.exception.UserNotFoundException;

import java.util.List;

public interface IUserService {
    List<UserDto> getUsers();
    void deleteUser(String email) throws UserNotFoundException;
    UserDto getUser(String email) throws UserNotFoundException;
    UserDto updateUser(UserUpdateRequestDto request) throws Exception;
}
