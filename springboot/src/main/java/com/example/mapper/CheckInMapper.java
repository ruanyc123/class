package com.example.mapper;

import com.example.entity.Account;
import com.example.entity.CheckIn;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface CheckInMapper {

    void add(CheckIn checkIn);


    List<CheckIn> selectAll(CheckIn checkIn);

    @Delete("delete from check_in where id=#{id}")
    void delete(int id);

    void deleteBatch(List<Integer> ids);

    void update(CheckIn checkIn);

    @Select("select * from check_in where id=#{Id}")
    CheckIn selectById(Integer Id);

    @Select("select * from check_in where activity_id = #{activityId} and volunteer_id = #{volunteerId} and sign_in_time=#{signInTime}")
    CheckIn selectByActivityIdAndVolunteerIdAndSignIn(Integer activityId, Integer volunteerId, String signIn);

    @Select("select * from check_in where activity_id = #{activityId} and volunteer_id = #{volunteerId}")
    CheckIn findByActivityIdAndVolunteerId(Long activityId, Integer integer);
}

