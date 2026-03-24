package com.example.service;

import cn.hutool.core.date.DateUtil;
import com.example.entity.*;
import com.example.entity.Posts;
import com.example.mapper.PostsMapper;
import com.example.mapper.PostTypeMapper;
import com.example.mapper.VolunteerMapper;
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
public class PostsService {
    @Autowired
    private PostsMapper postsMapper;
    @Autowired
    private PostTypeMapper postTypeMapper;
    @Autowired
    private TokenUtils tokenUtils;
    @Autowired
    private VolunteerMapper VolunteerMapper;

    public void add(Posts posts) {
        Account currentUser =TokenUtils.getCurrentUser();
        if (currentUser != null) {
            posts.setVolunteerId(currentUser.getId());
        }
        posts.setStatus("待审核");
        posts.setTime(DateUtil.now());
        posts.setViewCount(0);
        postsMapper.add(posts);
    }


    public PageInfo<Posts> selectPage(Posts posts, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Posts> postss = postsMapper.selectAll(posts);
        return PageInfo.of(postss);
    }

    public void update(Posts posts) {postsMapper.update(posts);}

    public void delete(int id) {
        postsMapper.delete(id);
    }

    public void deleteBatch(List<Integer> ids) {
        postsMapper.deleteBatch(ids);
    }

    public Posts selectById(Integer Id) {
        Posts posts=postsMapper.selectById(Id);
        if(!ObjectUtils.isEmpty(posts)){
            PostType postType=postTypeMapper.selectById(posts.getPostTypeId());
            if(!ObjectUtils.isEmpty(postType)){
                posts.setPostTypeName(postType.getName());
            }

            Volunteer volunteer= VolunteerMapper.selectById(posts.getVolunteerId());
            if(!ObjectUtils.isEmpty(volunteer)){
                posts.setVolunteerName(volunteer.getName());
            }
        }
        return posts;
    }

    public List<Posts> selectAll(Posts posts) {return postsMapper.selectAll(posts);}

    public List<Posts> loadHotPosts() {return postsMapper.loadHotPosts();}

    public void loadUpdateViewCount(Integer  id){
        Posts posts =postsMapper.selectById(id);
        if(!ObjectUtils.isEmpty(posts)){
            posts.setViewCount(posts.getViewCount()+1);
            postsMapper.update(posts);
        }
    }
}
