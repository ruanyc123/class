package com.example.service;

import com.example.entity.PostType;
import com.example.exception.CustomException;
import com.example.mapper.PostTypeMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class PostTypeService {
    @Autowired
    private PostTypeMapper postTypeMapper;
    public void add(PostType postType) {
        PostType a=postTypeMapper.selectByName(postType.getName());
        if(a!=null){
            throw new CustomException("500","活动类型已存在");
        }
        postTypeMapper.add(postType);
    }

    public List<PostType> selectAll(PostType postType) {
        return postTypeMapper.selectAll(postType);
    }

    public PageInfo<PostType> selectPage(PostType postType, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<PostType> postTypes = postTypeMapper.selectAll(postType);
        return PageInfo.of(postTypes);
    }

    public void update(PostType postType) {
        postTypeMapper.update(postType);
    }

    public void delete(int id) {
        postTypeMapper.delete(id);
    }

    public void deleteBatch(List<Integer> ids) {
        postTypeMapper.deleteBatch(ids);
    }

    public PostType selectById(Integer Id) {
        return postTypeMapper.selectById(Id);
    }
}
