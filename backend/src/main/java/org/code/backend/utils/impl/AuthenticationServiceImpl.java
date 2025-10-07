package org.code.backend.utils.impl;

import lombok.RequiredArgsConstructor;
import org.code.backend.dto.NewTokenRequest;
import org.code.backend.dto.SignUpRequest;
import org.code.backend.dto.UserDto;
import org.code.backend.enums.Role;
import org.code.backend.exception.UserAlreadyExistsException;
import org.code.backend.model.RefreshToken;
import org.code.backend.model.User;
import org.code.backend.repository.RefreshTokenRepo;
import org.code.backend.repository.UserRepository;
import org.code.backend.request.LoginRequest;
import org.code.backend.response.JwtAuthenticationResponse;
import org.code.backend.utils.AuthenticationService;
import org.code.backend.utils.JWTService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {
    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JWTService jwtService;
    private final RefreshTokenRepo refreshTokenRepo;

    @Override
    @Transactional
    public JwtAuthenticationResponse signup(SignUpRequest signUpRequest) {
        if (userRepo.existsByEmail(signUpRequest.getEmail())){
            throw new UserAlreadyExistsException(signUpRequest.getEmail() + " already exists");
        }
        User user = new User();
        user.setFirstName(signUpRequest.getFirstName());
        user.setLastName(signUpRequest.getLastName());
        user.setEmail(signUpRequest.getEmail());
        user.setPassword(passwordEncoder.encode(signUpRequest.getPassword()));
        user.setRole(signUpRequest.getRole().equals("ADMIN") ? Role.ADMIN : Role.USER);

        User newUser = userRepo.save(user);

        UserDto userDto = new UserDto();
        userDto.setId(newUser.getId());

        JwtAuthenticationResponse response = new JwtAuthenticationResponse();
        response.setMessage("Registration Successful");
        response.setUserDto(userDto);
        return response;
    }

    @Override
    @Transactional
    public JwtAuthenticationResponse signin(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                request.getEmail(), request.getPassword()));

        User user = userRepo.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password!"));

        String jwt = jwtService.generateToken(user, user.getId());
        String refreshToken = jwtService.generateRefreshToken(user);

        JwtAuthenticationResponse jwtAuthenticationResponse = new JwtAuthenticationResponse();
        jwtAuthenticationResponse.setToken(jwt);
        jwtAuthenticationResponse.setRefreshToken(refreshToken);

        UserDto userDto = new UserDto();
        userDto.setId(user.getId());
        userDto.setFirstName(user.getFirstName());
        userDto.setLastName(user.getLastName());
        userDto.setEmail(user.getEmail());
//        userDto.setRoles(user.getRole().toString().split(","));
        jwtAuthenticationResponse.setUserDto(userDto);
        return jwtAuthenticationResponse;
    }

    @Override
    @Transactional
    public JwtAuthenticationResponse genarateNewTokenUsingRefreshToken(NewTokenRequest newTokenRequest) throws Exception {
        RefreshToken refreshToken = refreshTokenRepo.findByRefreshToken(newTokenRequest.getRefreshToken()).get();
        if (jwtService.isRefreshTokenExpired(refreshToken)) {
            refreshTokenRepo.delete(refreshToken);
            throw new Exception("Refresh token was expired. Please make a new signin request");
        }
        var jwt = jwtService.generateToken(refreshToken.getUser(), refreshToken.getUser().getId());

        JwtAuthenticationResponse jwtAuthenticationResponse = new JwtAuthenticationResponse();
        jwtAuthenticationResponse.setMessage("New access token created!!!");
        jwtAuthenticationResponse.setToken(jwt);
        jwtAuthenticationResponse.setRefreshToken(newTokenRequest.getRefreshToken());

        User user = refreshToken.getUser();
        UserDto userDto = new UserDto();
        userDto.setId(user.getId());
        userDto.setFirstName(user.getFirstName());
        userDto.setLastName(user.getLastName());
        userDto.setEmail(user.getEmail());
//        userDto.setRoles(user.getRole().toString().split(","));
        jwtAuthenticationResponse.setUserDto(userDto);

        return jwtAuthenticationResponse;
    }

    @Override
    @Transactional
    public void logout(String refreshToken) {
        RefreshToken refreshTokenEntity = refreshTokenRepo.findByRefreshToken(refreshToken).get();
        refreshTokenRepo.delete(refreshTokenEntity);
    }
}
