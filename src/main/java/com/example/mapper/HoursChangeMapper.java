package com.example.mapper;

import com.example.entity.HoursChange;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface HoursChangeMapper {

    void add(HoursChange hoursChange);


    List<HoursChange> selectAll(HoursChange hoursChange);

    @Delete("delete from hours_change where id=#{id}")
    void delete(int id);

    void deleteBatch(List<Integer> ids);

    void update(HoursChange hoursChange);

    @Select("select * from hours_change where id=#{Id}")
    HoursChange selectById(Integer Id);


}

