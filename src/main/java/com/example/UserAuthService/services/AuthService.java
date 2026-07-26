package com.example.UserAuthService.services;
import com.example.UserAuthService.clients.EmailDto;
import com.example.UserAuthService.clients.KafkaProducerClient;
import com.example.UserAuthService.exceptions.PasswordMismatchException;
import com.example.UserAuthService.exceptions.UserAlreadyExistsException;
import com.example.UserAuthService.exceptions.UserNotSignedUpException;
import com.example.UserAuthService.models.Role;
import com.example.UserAuthService.models.State;
import  com.example.UserAuthService.models.User;
import com.example.UserAuthService.repos.RoleRepo;
import com.example.UserAuthService.repos.UserRepo;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class AuthService implements  IAuthService {
    @Autowired
    private UserRepo userRepo;

    @Autowired
    private RoleRepo roleRepo;

    @Autowired
    KafkaProducerClient kafkaProducerClient;

    private ObjectMapper objectMapper;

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
//        return userRepo.save(user);
        User savedUser = userRepo.save(user);
        EmailDto emailDto = new EmailDto();
        emailDto.setTo(email);
        emailDto.setFrom("mdikrark13@gmail.com");
        emailDto.setSubject("Welcome to Kafka Messaging");
        emailDto.setBody("Have a good learning experience");
        try{
            String message = objectMapper.writeValueAsString(emailDto);
            kafkaProducerClient.sendMessage("signup",message);
        }catch (JsonProcessingException exception){
            throw new RuntimeException("Something went bad");
        }
        return savedUser;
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
    @Transactional
    public  User assignRole(String email,List<Role> roles){
        User user = userRepo.findByEmail(email)
                .orElseThrow(() ->
                        new UserNotSignedUpException("User not found with email: " + email));

        List<Role> assignedRoles = new ArrayList<>();

        for (Role requestRole : roles) {

            Role role = roleRepo.findByValue(requestRole.getValue())
                    .orElseGet(() -> {
                        Role newRole = new Role();
                        newRole.setValue(requestRole.getValue());
                        return roleRepo.save(newRole);
                    });

            // Avoid duplicate roles
            if (!user.getRoles().contains(role)) {
                assignedRoles.add(role);
            }
        }

        user.getRoles().addAll(assignedRoles);
        return userRepo.save(user);

    }

}
