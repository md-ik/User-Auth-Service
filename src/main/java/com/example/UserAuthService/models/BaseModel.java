package com.example.UserAuthService.models;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.UUID;

@Setter
@Getter
@MappedSuperclass
public class BaseModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private Date createdOn;

    private Date lastUpdatedOn;

    private State state;
    public  BaseModel(){
        this.createdOn = new Date();
        this.lastUpdatedOn = new Date();
        this.state = State.ACTIVE;
    }
}
