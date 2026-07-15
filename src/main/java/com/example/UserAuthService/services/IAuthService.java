package com.example.UserAuthService.services;

import com.example.UserAuthService.models.User;

public interface IAuthService {
    public User signup(String name, String email, String password);
    public User login(String email,String password);
}
