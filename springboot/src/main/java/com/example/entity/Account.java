package com.example.entity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Account {
    private Integer id;
    private String username;
    private String password;
    private String role;
    private String newPassword;
    private String token;
}
