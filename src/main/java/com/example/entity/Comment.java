package com.example.entity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Comment {
    private Integer id;
    private Integer relId;
    private Integer volunteerId;
    private String details;
    private String time;
    private String volunteerName;
    private String module;
    private String relName;
    private String volunteerAvatar;
}
