package com.example.service;

import cn.hutool.core.date.DateUtil;
import com.example.entity.Notice;
import com.example.mapper.NoticeMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NoticeService {

    @Autowired
    private NoticeMapper noticeMapper;

    public void add(Notice  notice) {
        notice.setTime(DateUtil.now());
        noticeMapper.add(notice);
    }

    public List<Notice> selectAll(Notice  notice) {
        return noticeMapper.selectAll(notice);
    }

    public void delete(int id) {
        noticeMapper.deleteById(id);
    }

    public void deleteBatch(List<Integer> ids) {
        noticeMapper.deleteBatch(ids);
    }

    public void update(Notice  notice) {
        noticeMapper.update(notice);
    }

    public Notice selectById(Integer Id) {
        return noticeMapper.selectById(Id);
    }

    public PageInfo<Notice> selectPage(Notice  notice, int pageNum, int pageSize){
        PageHelper.startPage(pageNum, pageSize);
        List<Notice> postss = noticeMapper.selectAll(notice);
        return PageInfo.of(postss);
    }

}
