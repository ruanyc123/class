package com.example.entity;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class HoursChange {
    private Integer id;
    private Integer checkInId;//签到记录id
    private Integer activityId;
    private Integer volunteerId;
    private BigDecimal oldHours;
    private BigDecimal newHours;
    private String applyReason;//申请理由
    private String material;//佐证材料
    private String status;//处理状态
    private String refuseReason;//拒绝理由
    private String activityName;
    private String volunteerName;
    private String signInTime;//签到时间
    private String signOutTime;//签退时间
}
