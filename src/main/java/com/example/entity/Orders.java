package com.example.entity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Orders {

    private Integer id;
    private String orderNo;//订单号
    private Integer goodsId;//商品id
    private Integer volunteerId;//志愿者id
    private Integer num;//兑换数量
    private String time;//创建时间
    private Integer points;//消耗积分
    private String consigneeName;//收货人姓名
    private String consigneePhone;//收货人电话
    private String consigneeAddress;//收货人地址
    private String status;//订单状态
    private String goodsName;
    private String volunteerName;
}
