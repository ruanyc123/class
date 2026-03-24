package com.example.mapper;

import com.example.entity.Account;
import com.example.entity.Organizer;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface OrganizerMapper {
    Organizer selectByUsername(String name);

    void add(Organizer organizer);


    List<Organizer> selectAll(Organizer organizer);

    @Delete("delete from organizer where id=#{id}")
    void delete(int id);

    void deleteBatch(List<Integer> ids);

    void update(Organizer organizer);
    @Select("select * from organizer where id=#{userId}")
    Organizer selectById(Integer userId);
}
