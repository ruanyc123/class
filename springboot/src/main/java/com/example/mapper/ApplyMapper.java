package com.example.mapper;

import com.example.entity.Apply;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface ApplyMapper {

    void add(Apply apply);


    List<Apply> selectAll(Apply apply);

    @Delete("delete from apply where id=#{id}")
    void delete(int id);

    void deleteBatch(List<Integer> ids);

    void update(Apply apply);

    @Select("select * from apply where id=#{Id}")
    Apply selectById(Integer Id);

    @Select("select * from apply where activity_id = #{activityId} and volunteer_id = #{volunteerId} and status != '已拒绝' and status != '已取消'")
    Apply selectByActivityAndVolunteer(Integer activityId, Integer volunteerId);

    @Select("select * from apply where activity_id = #{activityId} and volunteer_id = #{volunteerId}")
    Apply getByActivityAndVolunteer(Integer activityId, Integer volunteerId);
}

