package com.example.UserAuthService.services;
import com.example.UserAuthService.exceptions.PasswordMismatchException;
import com.example.UserAuthService.exceptions.UserAlreadyExistsException;
import com.example.UserAuthService.exceptions.UserNotSignedUpException;
import com.example.UserAuthService.models.Role;
import com.example.UserAuthService.models.State;
import  com.example.UserAuthService.models.User;
import com.example.UserAuthService.repos.RoleRepo;
import com.example.UserAuthService.repos.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class AuthService implements  IAuthService {
    @Autowired
    private UserRepo userRepo;

    @Autowired
    private RoleRepo roleRepo;

    public User signup(String name, String email, String password) {
        Optional<User> optional = userRepo.findByEmail(email);
        if(optional.isPresent()){
            throw  new UserAlreadyExistsException("Email already exists. Please use different email Id");
        }
        User user = new User();
        user.setEmail(email);
        user.setName(name);
        user.setPassword(password); //hash this password

        List<Role> roles = new ArrayList<>();
        Role role = null;
        Optional<Role> roleOptional  = roleRepo.findByValue("NON_ADMIN");

        if(roleOptional.isEmpty()){
            role = new Role();
            role.setValue("NON_ADMIN");
            roleRepo.save(role);
        }else{
            role = roleOptional.get();
        }
        roles.add(role);

        user.setRoles(roles);
        return userRepo.save(user);
    }

    public User login(String email, String password) {
        Optional<User> userOptional = userRepo.findByEmail(email);
        if (userOptional.isEmpty() || userOptional.get().getState().equals(State.DELETED)) {
            throw new UserNotSignedUpException("Please signup first !!");
        }

        User user = userOptional.get();
        if (!user.getPassword().equals(password)) {
            throw new PasswordMismatchException("Passwords don't match");
        }
        user.setPassword(null);
        return user;
    }
}
