package com.example.mapper;

import com.example.entity.Account;
import com.example.entity.Volunteer;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;

public interface VolunteerMapper {
    Volunteer selectByUsername(String name);

    void add(Volunteer volunteer);


    List<Volunteer> selectAll(Volunteer volunteer);

    @Delete("delete from volunteer where id=#{id}")
    void delete(int id);

    void deleteBatch(List<Integer> ids);

    void update(Volunteer volunteer);
    @Select("select * from volunteer where id=#{userId}")
    Volunteer selectById(Integer userId);

    void updateHours();

    @Select("select * from volunteer where open_id=#{openId}")
    Volunteer selectByOpenId(String openId);
}
