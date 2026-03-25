package com.example.mapper;

import com.example.entity.PostType;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface PostTypeMapper {
    PostType selectByName(String name);

    void add(PostType postType);


    List<PostType> selectAll(PostType postType);

    @Delete("delete from post_type where id=#{id}")
    void delete(int id);

    void deleteBatch(List<Integer> ids);

    void update(PostType post_type);

    @Select("select * from post_type where id=#{Id}")
    PostType selectById(Integer Id);
}
