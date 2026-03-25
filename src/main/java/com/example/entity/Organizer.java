package com.example.entity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Organizer extends Account{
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
    private String status;
    private String refuseReason;//拒绝理由
}
