package com.example.UserAuthService.controllers;

import com.example.UserAuthService.exceptions.PasswordMismatchException;
import com.example.UserAuthService.exceptions.UserAlreadyExistsException;
import com.example.UserAuthService.exceptions.UserNotSignedUpException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ControllerAdvisor {

    @ExceptionHandler({UserNotSignedUpException.class, UserAlreadyExistsException.class, PasswordMismatchException.class})
    public ResponseEntity<String> handleException(Exception exception){
        return  new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
    }
}
