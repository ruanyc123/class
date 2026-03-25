package com.example.entity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class QRCodeDTO {

    private Long activityId;      // 活动 ID
    private String type;          // signIn/signOut
    private Long timestamp;       // 时间戳
    private String signature;     // 签名
    private String encryptedData; // 加密数据
}
