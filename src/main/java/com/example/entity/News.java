package com.example.entity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class News {
    private Integer id;
    private String name;
    private String content;
    private String time;
    private String source;
    private Integer viewCount;
}
