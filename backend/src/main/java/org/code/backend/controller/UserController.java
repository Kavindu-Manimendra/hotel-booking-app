package org.code.backend.controller;

import org.code.backend.dto.APIResponseDto;
import org.code.backend.dto.UserDto;
import org.code.backend.dto.UserUpdateRequestDto;
import org.code.backend.exception.UserNotFoundException;
import org.code.backend.service.IUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class UserController {
    private final IUserService userService;

    @GetMapping("/all")
    public ResponseEntity<APIResponseDto> getUsers(){
        APIResponseDto apiResponseDto = new APIResponseDto();
        try {
            List<UserDto> userDtos = userService.getUsers();
            apiResponseDto.setMessage("Users retrieved successfully!");
            apiResponseDto.setData(userDtos);
            return ResponseEntity.status(HttpStatus.OK).body(apiResponseDto);
        } catch (Exception e) {
            apiResponseDto.setMessage("Users retrieval failed!");
            apiResponseDto.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(apiResponseDto);
        }
    }

    @GetMapping("/get-user-by-email/{email}")
    public ResponseEntity<APIResponseDto> getUserByEmail(@PathVariable("email") String email){
        APIResponseDto apiResponseDto = new APIResponseDto();
        try{
            UserDto theUser = userService.getUser(email);
            apiResponseDto.setMessage("User retrieved successfully!");
            apiResponseDto.setData(theUser);
            return ResponseEntity.status(HttpStatus.OK).body(apiResponseDto);
        }catch (UserNotFoundException e){
            apiResponseDto.setMessage("User not found!");
            apiResponseDto.setData(null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiResponseDto);
        }catch (Exception e){
            apiResponseDto.setMessage("Something went wrong!");
            apiResponseDto.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(apiResponseDto);
        }
    }

    @PutMapping("/update")
    public ResponseEntity<APIResponseDto> updateUser(@RequestBody UserUpdateRequestDto request){
        APIResponseDto apiResponseDto = new APIResponseDto();
        try {
            UserDto theUser = userService.updateUser(request);
            apiResponseDto.setMessage("User updated successfully!");
            apiResponseDto.setData(theUser);
            return ResponseEntity.status(HttpStatus.OK).body(apiResponseDto);
        } catch (UserNotFoundException e){
            apiResponseDto.setMessage("User not found!");
            apiResponseDto.setData(null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiResponseDto);
        } catch (Exception e){
            apiResponseDto.setMessage(e.getMessage());
            apiResponseDto.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(apiResponseDto);
        }
    }

    @DeleteMapping("/delete/{email}")
    public ResponseEntity<APIResponseDto> deleteUser(@PathVariable("email") String email){
        APIResponseDto apiResponseDto = new APIResponseDto();
        try{
            userService.deleteUser(email);
            apiResponseDto.setMessage("User deleted successfully!");
            apiResponseDto.setData(null);
            return ResponseEntity.status(HttpStatus.OK).body(apiResponseDto);
        }catch (UserNotFoundException e){
            apiResponseDto.setMessage("User not found!");
            apiResponseDto.setData(null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiResponseDto);
        }catch (Exception e){
            apiResponseDto.setMessage("Something went wrong!");
            apiResponseDto.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(apiResponseDto);
        }
    }
}
