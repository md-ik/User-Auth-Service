package com.example.UserAuthService.controllers;

import com.example.UserAuthService.dtos.LoginRequestDto;
import com.example.UserAuthService.dtos.SignupRequestDto;
import com.example.UserAuthService.dtos.UserDto;
import com.example.UserAuthService.exceptions.UnAuthorizedAccessException;
import com.example.UserAuthService.models.Role;
import com.example.UserAuthService.models.User;
import com.example.UserAuthService.services.IAuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("auth")
public class AuthController {

    @Autowired
    private IAuthService authService;
    @PostMapping("/signup")
    public ResponseEntity<UserDto> signup(@RequestBody SignupRequestDto signupRequesDto){
        try{
            User user  = authService.signup(
                    signupRequesDto.getName(),
                    signupRequesDto.getEmail(),
                    signupRequesDto.getPassword()
            );
            return new ResponseEntity<>(from(user), HttpStatus.OK);
        } catch (Exception exception) {
            throw exception;
        }

    }

    @PostMapping("/login")
    public ResponseEntity<UserDto> login(@RequestBody LoginRequestDto loginRequestDto) {
        try{
            System.out.println("test");
            User user = authService.login(loginRequestDto.getEmail(),loginRequestDto.getPassword());
            return  new ResponseEntity<>(from(user),HttpStatus.OK);
        } catch (Exception exception) {

            throw exception;
        }
    }
    @PatchMapping("/assignROle")
    public ResponseEntity<UserDto> updateUserRole(@RequestBody SignupRequestDto signupRequestDto){
        boolean admin  = true;
        if(!admin){
            throw  new UnAuthorizedAccessException("Only admin can assign role");
        }
        User user  = authService.assignRole(signupRequestDto.getEmail(),signupRequestDto.getRoles());
        return new ResponseEntity<>(from(user),HttpStatus.OK);
    }

    public UserDto from(User user) {
        UserDto userDto = new UserDto();
        userDto.setEmail(user.getEmail());
        userDto.setName(user.getName());
        userDto.setId(user.getId());
        List<String> roles = new ArrayList<>();
        for(Role role : user.getRoles()) {
            roles.add(role.getValue());
        }
        userDto.setRoles(roles);
        return userDto;
    }
}
