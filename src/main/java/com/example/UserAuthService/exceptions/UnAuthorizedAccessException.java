package com.example.UserAuthService.exceptions;

public class UnAuthorizedAccessException extends   RuntimeException{
//    super(message);
    public UnAuthorizedAccessException(String message){
        super(message);
    }
}
