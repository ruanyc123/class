package com.example.mapper;


import com.example.entity.Comment;
import com.example.entity.Posts;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface CommentMapper {


    void add(Comment comment);


    List<Comment> selectAll(Comment comment);

    @Delete("delete from comment where id=#{id}")
    void delete(int id);

    void deleteBatch(List<Integer> ids);

    void update(Comment comment);

    @Select("select * from comment where id=#{Id}")
    Comment selectById(Integer Id);


}
