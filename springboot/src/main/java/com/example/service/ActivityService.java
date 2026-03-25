package com.example.service;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.example.entity.*;

import com.example.exception.CustomException;
import com.example.mapper.ActivityMapper;

import com.example.mapper.ActivityTypeMapper;
import com.example.mapper.OrganizerMapper;
import com.example.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.List;
import java.util.Objects;

@Slf4j
@Service
public class ActivityService {
    @Autowired
    private ActivityMapper activityMapper;
    @Autowired
    private ActivityTypeMapper activityTypeMapper;
    @Autowired
    private OrganizerMapper organizerMapper;
    @Autowired
    private TokenUtils tokenUtils;
    public void add(Activity activity) {
        activity.setTime(DateUtil.now());
        activity.setCurrentNum(0);
        if(DateUtil.compare(DateUtil.date(),DateUtil.parse(activity.getApplyTime()))>0){
            throw new CustomException("500","报名开始时间不能早于当前时间");
        }
        if(DateUtil.compare(DateUtil.parse(activity.getApplyTime()),DateUtil.parse(activity.getStartTime()))>0){
            throw new CustomException("500","报名开始时间不能晚于活动开始时间");
        }
        if(DateUtil.compare(DateUtil.date(),DateUtil.parse(activity.getStartTime()))>=0){
            throw new CustomException("500","活动开始时间不能早于当前时间");
        }
        if(DateUtil.compare(DateUtil.date(),DateUtil.parse(activity.getEndTime()))>=0){
            throw new CustomException("500","活动结束时间不能早于当前时间");
        }
        if(DateUtil.compare(DateUtil.parse(activity.getStartTime()),DateUtil.parse(activity.getEndTime()))>=0){
            throw new CustomException("500","活动开始时间不能晚于活动结束时间");
        }
        activity.setOrganizerId(Objects.requireNonNull(TokenUtils.getCurrentUser()).getId());
        activity.setStatus("审核中");
        activityMapper.add(activity);
    }


    public PageInfo<Activity> selectPage(Activity activity, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Activity> activitys = activityMapper.selectAll(activity);
        DateTime now = DateUtil.date();
        for (Activity activity1:activitys) {
            Organizer organizer=  organizerMapper.selectById(activity1.getOrganizerId());
            if(!ObjectUtils.isEmpty(organizer)){
                activity1.setOrganizerName(organizer.getName());
            }
            if((DateUtil.compare(DateUtil.parse(activity1.getApplyTime()),now)<=0)&& Objects.equals(activity1.getStatus(), "筹备中")){
                activity1.setStatus("报名中");
                this.update(activity1);
            }
            if((DateUtil.compare(DateUtil.parse(activity1.getStartTime()),now)<=0)&& Objects.equals(activity1.getStatus(), "报名中")){
                activity1.setStatus("进行中");
                this.update(activity1);
            }
            if((DateUtil.compare(DateUtil.parse(activity1.getEndTime()),now)<=0)&& Objects.equals(activity1.getStatus(), "进行中")){
                activity1.setStatus("已结束");
                this.update(activity1);
            }
        }
        return PageInfo.of(activitys);
    }

    public void update(Activity activity) {
//        if(DateUtil.compare(DateUtil.date(),DateUtil.parse(activity.getApplyTime()))>0){
//            throw new CustomException("500","报名开始时间不能早于当前时间");
//        }
        if(DateUtil.compare(DateUtil.parse(activity.getApplyTime()),DateUtil.parse(activity.getStartTime()))>0){
            throw new CustomException("500","报名开始时间不能晚于活动开始时间");
        }
//        if(DateUtil.compare(DateUtil.date(),DateUtil.parse(activity.getStartTime()))>=0){
//            throw new CustomException("500","活动开始时间不能早于当前时间");
//        }
//        if(DateUtil.compare(DateUtil.date(),DateUtil.parse(activity.getEndTime()))>=0){
//            throw new CustomException("500","活动结束时间不能早于当前时间");
//        }
        if(DateUtil.compare(DateUtil.parse(activity.getStartTime()),DateUtil.parse(activity.getEndTime()))>=0){
            throw new CustomException("500","活动开始时间不能晚于活动结束时间");
        }
        activityMapper.update(activity);
    }

    public void delete(int id) {
        activityMapper.delete(id);
    }

    public void deleteBatch(List<Integer> ids) {
        activityMapper.deleteBatch(ids);
    }

    public Activity selectById(Integer Id) {
        Activity activity=activityMapper.selectById(Id);
        if(!ObjectUtils.isEmpty(activity)){
            ActivityType activityType=activityTypeMapper.selectById(activity.getActivityTypeId());
            if(!ObjectUtils.isEmpty(activityType)){
                activity.setActivityTypeName(activityType.getName());
            }

        }
        return activity;
    }

    public List<Activity> selectAll(Activity activity) {
        return activityMapper.selectAll(activity);
    }
}
