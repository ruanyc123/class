package com.example.entity;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CheckIn {
    private Integer id;
    private Integer ActivityId;
    private Integer volunteerId;
    private Integer organizerId;
    private String signInTime;//签到时间
    private String signOutTime;//签退时间
    private String checkInStatus;//签到状态
    private String status;//认证状态
   private String ActivityName;
   private String volunteerName;
   private String organizerName;
   private BigDecimal hours;//工时
    private String reason;//未通过认证理由
}
