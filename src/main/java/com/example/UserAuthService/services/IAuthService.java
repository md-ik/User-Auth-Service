package com.example.UserAuthService.services;

import com.example.UserAuthService.models.Role;
import com.example.UserAuthService.models.User;

import java.util.List;

public interface IAuthService {
    public User signup(String name, String email, String password);
    public User login(String email,String password);
    public  User assignRole(String email, List<Role> roles);
}
