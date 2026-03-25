package com.example.mapper;

import com.example.entity.Notice;

import java.util.List;

public interface NoticeMapper {

    void add(Notice  notice);

    List<Notice> selectAll(Notice notice);

    void deleteById(int id);

    void deleteBatch(List<Integer> ids);

    void update(Notice notice);

    Notice selectById(Integer Id);
}
