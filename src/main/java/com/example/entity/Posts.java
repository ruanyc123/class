package com.example.entity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Posts {
    private Integer id;
    private String name;
    private Integer postTypeId;
    private Integer volunteerId;
    private String img;
    private String intro;//简介
    private String content;//内容
    private String status;
    private String time;//创建时间
    private String postTypeName;
    private Integer viewCount;//浏览量
    private String volunteerName;
}
