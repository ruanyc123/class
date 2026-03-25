package com.example.entity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Apply {
    private Integer id;
    private Integer ActivityId;
    private Integer volunteerId;
    private String status;
    private String reason;//报名理由
    private String refuseReason;//拒绝理由
    private String time;//创建时间
   private String ActivityName;
   private String VolunteerName;
   private String startTime;//活动开始时间
   private String endTime;//活动结束时间
    private Integer organizerId;//组织者id
    private String organizerName;
}
