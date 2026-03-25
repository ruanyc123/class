package com.example.service;

import cn.hutool.core.date.DateUtil;
import com.example.entity.*;
import com.example.mapper.ActivityMapper;
import com.example.mapper.CommentMapper;
import com.example.mapper.PostsMapper;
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
public class CommentService {
    @Autowired
    private CommentMapper commentMapper;
    @Autowired
    private PostsMapper postsMapper;
    @Autowired
    private ActivityMapper ActivityMapper;
    @Autowired
    private TokenUtils tokenUtils;
    @Autowired
    private VolunteerMapper VolunteerMapper;

    public void add(Comment comment) {

        comment.setTime(DateUtil.now());
        commentMapper.add(comment);
    }


    public PageInfo<Comment> selectPage(Comment comment, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Comment> comments = commentMapper.selectAll(comment);
        for(Comment com:comments){
            if(com.getModule().equals("帖子")){
                Posts posts=postsMapper.selectById(com.getRelId());
                com.setRelName(posts.getName());
            }
            if(com.getModule().equals("活动")){
                Activity activity=ActivityMapper.selectById(com.getRelId());
                com.setRelName(activity.getName());
            }
        }
        return PageInfo.of(comments);
    }

    public void update(Comment comment) {

        commentMapper.update(comment);
    }

    public void delete(int id) {
        commentMapper.delete(id);
    }

    public void deleteBatch(List<Integer> ids) {
        commentMapper.deleteBatch(ids);
    }

    public Comment selectById(Integer Id) {
        return commentMapper.selectById(Id);
    }

    public List<Comment> selectAll(Comment comment) {
        return commentMapper.selectAll(comment);
    }



}
