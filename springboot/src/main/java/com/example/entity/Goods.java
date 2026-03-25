package com.example.entity;


import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
public class Goods {

    private Integer id;
    private String name;
    private String img;
    private String intro;//简介
    private String points;
    private String unit;//商品单位
    private Integer inventory;//库存
}
