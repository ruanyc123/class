package com.example.entity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Activity {
    private Integer id;
    private String name;
    private Integer activityTypeId;
    private String img;
    private String intro;//活动简介
    private String startTime;
    private String endTime;
    private String applyTime;//报名时间
    private Integer points;
    private String address;
    private String content;//活动内容
    private Integer maxNum;
    private Integer currentNum;
    private String status;
    private String time;//创建时间
    private String activityTypeName;
    private boolean collectFlag;//是否收藏
    private String organizerName;
    private Integer organizerId;
    private String refuseReason;//拒绝理由
}
