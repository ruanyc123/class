package com.example.mapper;


import com.example.entity.Posts;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface PostsMapper {
    Posts selectByName(String name);

    void add(Posts posts);


    List<Posts> selectAll(Posts posts);

    @Delete("delete from posts where id=#{id}")
    void delete(int id);

    void deleteBatch(List<Integer> ids);

    void update(Posts posts);
    @Select("select * from posts where id=#{Id}")
    Posts selectById(Integer Id);


    List<Posts> loadHotPosts();
}
