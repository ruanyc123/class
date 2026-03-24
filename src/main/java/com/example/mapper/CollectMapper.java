package com.example.mapper;

import com.example.entity.ActivityType;
import com.example.entity.Collect;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface CollectMapper {
    Collect select(Collect collect);

    void add(Collect collect);


    List<Collect> selectAll(Collect collect);

    @Delete("delete from Collect where activity_id=#{activityId} and volunteer_id=#{volunteerId}")
    void delete(Collect collect);

    void deleteBatch(List<Integer> ids);

    void update(Collect collect);
}
