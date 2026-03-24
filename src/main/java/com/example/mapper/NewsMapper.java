package com.example.mapper;

import com.example.entity.News;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface NewsMapper {

    void add(News news);


    List<News> selectAll(News news);

    @Delete("delete from news where id=#{id}")
    void delete(int id);

    void deleteBatch(List<Integer> ids);

    void update(News news);

    @Select("select * from news where id=#{Id}")
    News selectById(Integer Id);

    List<News> loadHotNews();

}

