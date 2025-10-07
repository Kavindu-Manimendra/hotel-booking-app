package org.code.backend.service;

import org.code.backend.dto.UserDto;
import org.code.backend.dto.UserUpdateRequestDto;
import org.code.backend.exception.UserNotFoundException;
import org.code.backend.model.User;
import org.code.backend.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService implements IUserService {
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public List<UserDto> getUsers() {
        List<UserDto> userDtos = new ArrayList<>();
        List<User> users = userRepository.findAll();
        for (User user : users) {
            userDtos.add(convertUserToDto(user));
        }
        return userDtos;
    }

    @Override
    @Transactional
    public void deleteUser(String email) throws UserNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));

        userRepository.delete(user);
    }

    @Override
    @Transactional
    public UserDto updateUser(UserUpdateRequestDto request) throws Exception {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + request.getEmail()));

        validateUpdateRequest(request);

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new Exception("Passwords do not match");
        }

        if (StringUtils.hasText(request.getFirstName())) {
            user.setFirstName(request.getFirstName());
        }
        if (StringUtils.hasText(request.getLastName())) {
            user.setLastName(request.getLastName());
        }
        if (StringUtils.hasText(request.getEmail())) {
            user.setEmail(request.getEmail());
        }
        if (StringUtils.hasText(request.getPassword())) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        return convertUserToDto(userRepository.save(user));
    }

    @Override
    public UserDto getUser(String email) throws UserNotFoundException {
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));
            UserDto userDto = convertUserToDto(user);
            return userDto;
    }

    private void validateUpdateRequest(UserUpdateRequestDto request) throws Exception {
        if (!StringUtils.hasText(request.getFirstName()) &&
                !StringUtils.hasText(request.getLastName()) &&
                !StringUtils.hasText(request.getEmail()) &&
                !StringUtils.hasText(request.getPassword())) {
            throw new Exception("At least one field must be provided to update");
        }
    }

    private UserDto convertUserToDto(User user) {
        return modelMapper.map(user, UserDto.class);
    }
}
