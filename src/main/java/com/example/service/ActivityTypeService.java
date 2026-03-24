package com.example.service;

import com.example.common.enums.RoleEnum;
import com.example.entity.Account;
import com.example.entity.ActivityType;
import com.example.exception.CustomException;
import com.example.mapper.ActivityTypeMapper;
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
public class ActivityTypeService {
    @Autowired
    private ActivityTypeMapper activityTypeMapper;
    public void add(ActivityType activityType) {
        ActivityType a=activityTypeMapper.selectByName(activityType.getName());
        if(a!=null){
            throw new CustomException("500","活动类型已存在");
        }
        activityTypeMapper.add(activityType);
    }

    public List<ActivityType> selectAll(ActivityType activityType) {
        return activityTypeMapper.selectAll(activityType);
    }

    public PageInfo<ActivityType> selectPage(ActivityType activityType, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<ActivityType> activityTypes = activityTypeMapper.selectAll(activityType);
        return PageInfo.of(activityTypes);
    }

    public void update(ActivityType activityType) {
        activityTypeMapper.update(activityType);
    }

    public void delete(int id) {
        activityTypeMapper.delete(id);
    }

    public void deleteBatch(List<Integer> ids) {
        activityTypeMapper.deleteBatch(ids);
    }

    public ActivityType selectById(Integer Id) {
        return activityTypeMapper.selectById(Id);
    }
}
