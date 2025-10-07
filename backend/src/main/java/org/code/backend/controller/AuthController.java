package org.code.backend.controller;

import org.code.backend.dto.APIResponseDto;
import org.code.backend.dto.NewTokenRequest;
import org.code.backend.dto.SignUpRequest;
import org.code.backend.request.LoginRequest;
import org.code.backend.response.JwtAuthenticationResponse;
import lombok.RequiredArgsConstructor;
import org.code.backend.utils.AuthenticationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {
    private final AuthenticationService authenticationService;

    @GetMapping
    public ResponseEntity<String> testing() {
        return ResponseEntity.ok("success");
    }

    @PostMapping("/register-user")
    public ResponseEntity<APIResponseDto> registerUser(@RequestBody SignUpRequest request){
        APIResponseDto apiResponseDto = new APIResponseDto();
        try{
            JwtAuthenticationResponse response = authenticationService.signup(request);
            apiResponseDto.setMessage("Registered Successfully!");
            apiResponseDto.setData(response.getUserDto());
            return ResponseEntity.status(HttpStatus.CREATED).body(apiResponseDto);
        }catch (Exception e){
            apiResponseDto.setMessage("Registration failed!");
            apiResponseDto.setData(null);
            return ResponseEntity.status(HttpStatus.CONFLICT).body(apiResponseDto);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<APIResponseDto> login(@RequestBody LoginRequest request){
        APIResponseDto apiResponseDto = new APIResponseDto();
        try {
            JwtAuthenticationResponse response = authenticationService.signin(request);
            apiResponseDto.setMessage("Login Successfully!");
            apiResponseDto.setData(response);
            return ResponseEntity.status(HttpStatus.OK).body(apiResponseDto);
        } catch (Exception e){
            apiResponseDto.setMessage("Login failed!");
            apiResponseDto.setData(null);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(apiResponseDto);
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<APIResponseDto> refresh(@RequestBody NewTokenRequest newTokenRequest) {
        APIResponseDto apiResponseDto = new APIResponseDto();
        try {
            JwtAuthenticationResponse jwtResponse = authenticationService
                    .genarateNewTokenUsingRefreshToken(newTokenRequest);
            apiResponseDto.setMessage("New access token created Successfully!");
            apiResponseDto.setData(jwtResponse);
            return ResponseEntity.status(HttpStatus.OK).body(apiResponseDto);
        } catch (Exception e) {
            apiResponseDto.setMessage("New access token creation failed!");
            apiResponseDto.setData(null);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(apiResponseDto);
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<APIResponseDto> logout(@RequestBody NewTokenRequest refreshToken) {
        APIResponseDto apiResponseDto = new APIResponseDto();
        try {
            authenticationService.logout(refreshToken.getRefreshToken());
            apiResponseDto.setMessage("Logout Successfully!");
            apiResponseDto.setData(null);
            return ResponseEntity.status(HttpStatus.OK).body(apiResponseDto);
        } catch (Exception e) {
            apiResponseDto.setMessage("Something went wrong! Please go to login page.");
            apiResponseDto.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(apiResponseDto);
        }
    }
}
