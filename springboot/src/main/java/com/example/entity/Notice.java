package com.example.entity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Notice {
    private Integer id;
    private String title;
    private String content;
    private String time;
}
