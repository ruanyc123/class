package com.example.service;

import com.example.entity.ActivityType;
import com.example.entity.Collect;
import com.example.exception.CustomException;
import com.example.mapper.CollectMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class CollectService {
    @Autowired
    private CollectMapper collectMapper;
    public void add(Collect collect) {
        Collect a=collectMapper.select(collect);
        if(a!=null){
            throw new CustomException("500","该活动已存收藏");
        }
        collectMapper.add(collect);
    }

    public List<Collect> selectAll(Collect collect) {
        return collectMapper.selectAll(collect);
    }

    public PageInfo<Collect> selectPage(Collect collect, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Collect> collect1 = collectMapper.selectAll(collect);
        return PageInfo.of(collect1);
    }

    public void update(Collect collect) {
        collectMapper.update(collect);
    }

    public void delete(Collect collect) {
        collectMapper.delete(collect);
    }

    public void deleteBatch(List<Integer> ids) {
        collectMapper.deleteBatch(ids);
    }


}
