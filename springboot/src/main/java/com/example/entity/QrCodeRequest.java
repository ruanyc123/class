package com.example.entity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
// 二维码请求
public class QrCodeRequest {
    private Long activityId;
    private String type;
}
