package com.example.entity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Admin extends Account{
    /** 主键ID */
    private Integer id;
    /** 账号 */
    private String username;
    private String password;
    private String name;
    private String avatar;
    private String role;
    private String phone;
    private String email;
}
