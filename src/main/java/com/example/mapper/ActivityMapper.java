package com.example.mapper;

import com.example.entity.Account;
import com.example.entity.Activity;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface ActivityMapper {
    Activity selectByName(String name);

    void add(Activity activity);


    List<Activity> selectAll(Activity activity);

    @Delete("delete from activity where id=#{id}")
    void delete(int id);

    void deleteBatch(List<Integer> ids);

    void update(Activity activity);
    @Select("select * from activity where id=#{Id}")
    Activity selectById(Integer Id);
}
