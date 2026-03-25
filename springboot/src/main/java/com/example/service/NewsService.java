package com.example.service;

import cn.hutool.core.date.DateUtil;
import com.example.common.enums.RoleEnum;
import com.example.entity.Account;
import com.example.entity.News;
import com.example.exception.CustomException;
import com.example.mapper.NewsMapper;
import com.example.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.List;

@Slf4j
@Service
public class NewsService {
    @Autowired
    private NewsMapper newsMapper;
    public void add(News news) {
        news.setViewCount(0);
        news.setTime(DateUtil.now());
        newsMapper.add(news);
    }


    public PageInfo<News> selectPage(News news, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<News> newss = newsMapper.selectAll(news);
        return PageInfo.of(newss);
    }

    public void update(News news) {
        newsMapper.update(news);
    }

    public void delete(int id) {
        newsMapper.delete(id);
    }

    public void deleteBatch(List<Integer> ids) {
        newsMapper.deleteBatch(ids);
    }

    public News selectById(Integer userId) {
        return newsMapper.selectById(userId);
    }

    public List<News> selectAll(News news) {
        return newsMapper.selectAll(news);
    }

    public List< News> loadHotNews(){
        return newsMapper.loadHotNews();
    }

    public void loadUpdateViewCount(Integer id){
        News news =newsMapper.selectById(id);
        if(!ObjectUtils.isEmpty(news)){
            news.setViewCount(news.getViewCount()+1);
            newsMapper.update(news);
        }
    }
}
