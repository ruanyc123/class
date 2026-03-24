package com.example.mapper;

import com.example.entity.Account;
import com.example.entity.Admin;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface AdminMapper {
    Admin selectByUsername(String name);

    void add(Admin admin);


    List<Admin> selectAll(Admin admin);

    @Delete("delete from admin where id=#{id}")
    void delete(int id);

    void deleteBatch(List<Integer> ids);

    void update(Admin admin);
    @Select("select * from admin where id=#{userId}")
    Account selectById(Integer userId);
}
