package com.example.service;

import cn.hutool.core.date.DateUtil;
import com.example.common.enums.RoleEnum;
import com.example.entity.*;
import com.example.exception.CustomException;
import com.example.mapper.*;
import com.example.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.time.Instant;
import java.util.List;

@Slf4j
@Service
public class OrdersService {
    @Autowired
    private OrdersMapper ordersMapper;
    @Autowired
    private GoodsMapper goodsMapper;
    @Autowired
    private VolunteerMapper VolunteerMapper;

    public void add(Orders orders) {
        Volunteer volunteer=VolunteerMapper.selectById(orders.getId());
        if(ObjectUtils.isEmpty(volunteer)){
            throw new CustomException("500","用户不存在");
        }else{
            if(volunteer.getPoints()<orders.getPoints()){
                throw new CustomException("500","积分不足");
            }else{
                volunteer.setPoints(volunteer.getPoints()-orders.getPoints());
                VolunteerMapper.update(volunteer);
            }
        }
        orders.setTime(DateUtil.now());
        //根据时间戳生成订单编号
        Instant now = Instant.now();
        long epochMilli = now.toEpochMilli();
        orders.setOrderNo(String.valueOf(epochMilli));
        ordersMapper.add(orders);
        //删除库存
        Goods goods=goodsMapper.selectById(orders.getGoodsId());
        goods.setInventory(goods.getInventory()-orders.getNum());
        goodsMapper.update(goods);

    }


    public PageInfo<Orders> selectPage(Orders orders, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        Account currentUser = TokenUtils.getCurrentUser();
        if (currentUser != null && RoleEnum.VOLUNTEER.name().equals(currentUser.getRole())) {
            orders.setVolunteerId(currentUser.getId());
        }
        List<Orders> ordersList = ordersMapper.selectAll(orders);
        return PageInfo.of(ordersList);
    }

    public void update(Orders orders) {

        ordersMapper.update(orders);
    }

    public void delete(int id) {
        ordersMapper.delete(id);
    }

    public void deleteBatch(List<Integer> ids) {
        ordersMapper.deleteBatch(ids);
    }

    public Orders selectById(Integer Id) {
        return ordersMapper.selectById(Id);
    }

    public List<Orders> selectAll(Orders orders) {
        return ordersMapper.selectAll(orders);
    }




}
