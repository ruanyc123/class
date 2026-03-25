package com.example.entity;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class Volunteer extends Account{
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
    private String identityName;
    private String identityNo;
    private String identityFrontImg;
    private String identityBackImg;
    private String refuseReason;
    private String status;
    private Integer points;
    private BigDecimal hours;
    private String openId;//微信登录的openId
}
