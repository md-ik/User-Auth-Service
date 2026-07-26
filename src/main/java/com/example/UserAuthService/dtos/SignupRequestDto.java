package com.example.UserAuthService.dtos;

import com.example.UserAuthService.models.Role;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class SignupRequestDto {

    private String name;
    private String email;
    private String password;
    private List<Role> roles;
}
