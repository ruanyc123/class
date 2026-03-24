package com.example.mapper;


import com.example.entity.Orders;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface OrdersMapper {


    void add(Orders orders);


    List<Orders> selectAll(Orders orders);

    @Delete("delete from orders where id=#{id}")
    void delete(int id);

    void deleteBatch(List<Integer> ids);

    void update(Orders orders);

    @Select("select * from orders where id=#{Id}")
    Orders selectById(Integer Id);


}
