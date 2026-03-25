package com.example.service;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.example.common.enums.RoleEnum;
import com.example.entity.*;
import com.example.exception.CustomException;
import com.example.mapper.ActivityMapper;
import com.example.mapper.ApplyMapper;
import com.example.mapper.CheckInMapper;
import com.example.mapper.VolunteerMapper;
import com.example.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.apache.commons.lang3.time.DateUtils;
import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class ApplyService {
    @Autowired
    private ApplyMapper applyMapper;
    @Autowired
    private ActivityMapper activityMapper;
    @Autowired
    private VolunteerMapper volunteerMapper;
    @Autowired
    private CheckInMapper checkInMapper;
    public void add(Apply apply) {
        Activity activity=activityMapper.selectById(apply.getActivityId());
        if(DateUtil.compare(DateUtil.date(),DateUtil.parse(activity.getStartTime()))>=0){
            throw new CustomException("500","活动已开始不能报名！");
        }
        if(DateUtil.compare(DateUtil.date(),DateUtil.parse(activity.getEndTime()))>=0){
            throw new CustomException("500","活动已结束不能报名！");
        }
        if(activity.getCurrentNum()>=activity.getMaxNum()){
            throw new CustomException("500","活动参加人数已满，不能报名！");
        }
        if(applyMapper.selectByActivityAndVolunteer(activity.getId(),apply.getVolunteerId())!=null){
            throw new CustomException("500","该活动您已有正在审核的报名信息或者已经报名成功，不可重复报名");
        }
        apply.setTime(DateUtil.now());
        apply.setOrganizerId(activity.getOrganizerId());
        applyMapper.add(apply);
    }


    public PageInfo<Apply> selectPage(Apply apply, int pageNum, int pageSize) {
        Account currentUser = TokenUtils.getCurrentUser();
        if (RoleEnum.VOLUNTEER.name().equals(currentUser.getRole())) {
            apply.setVolunteerId(currentUser.getId());
        }
        if (RoleEnum.ORGANIZER.name().equals(currentUser.getRole())) {
            apply.setOrganizerId(currentUser.getId());
        }
        PageHelper.startPage(pageNum, pageSize);
        List<Apply> applys = applyMapper.selectAll(apply);
        return PageInfo.of(applys);
    }


    public List< Apply> selectAll(Apply apply) {
        return applyMapper.selectAll(apply);
    }

    public void update(Apply apply) {
        Activity activity=activityMapper.selectById(apply.getActivityId());
        if(apply.getStatus().equals("已取消")||apply.getStatus().equals("已拒绝")){
            //活动人数减一
            activity.setCurrentNum(activity.getCurrentNum()-1);
            activityMapper.update(activity);
        }else if(apply.getStatus().equals("待签退")){
            Date startTime=DateUtil.parse(activity.getStartTime());
            Date before15=DateUtils.addMinutes(startTime,-15);
            Date after15=DateUtils.addMinutes(startTime,15);
            if(DateUtil.compare(DateUtil.date(),before15)<0){
                throw new CustomException("500","活动开始前15分钟才可签到");
            }
            if(DateUtil.compare(DateUtil.date(),after15)>0){
                throw new CustomException("500","活动只能在开始时间前后15分钟内签到，签到时间已过");
            }else {
                //新增签到记录
                CheckIn checkIn = new CheckIn();
                checkIn.setActivityId(activity.getId());
                checkIn.setVolunteerId(apply.getVolunteerId());
                checkIn.setSignInTime(DateUtil.now());
                checkIn.setStatus("已签到");
                checkInMapper.add(checkIn);
            }

        }else if(apply.getStatus().equals("待评价")){
            Date before15=DateUtils.addMinutes(DateUtil.parse(activity.getEndTime()),-15);
            if(DateUtil.compare(DateUtil.date(),before15)<0) {
                throw new CustomException("500", "活动结束时间前15分钟内才可签退");
            }
//            }else{
//                //新增签退记录
//                CheckIn checkIn = checkInMapper.selectByActivityIdAndVolunteerIdAndSignIn(apply.getActivityId(), apply.getVolunteerId(),apply.);
//                if (ObjectUtil.isNotEmpty(checkIn)) {
//                    checkIn.setSignOutTime(DateUtil.now());
//                    checkIn.setStatus("已签退");
//                    checkInMapper.update(checkIn);
//
////                    把对应积分给志愿者
//                    Volunteer volunteer = volunteerMapper.selectById(apply.getVolunteerId());
//                    if (ObjectUtil.isNotEmpty(volunteer)) {
//                        volunteer.setPoints(volunteer.getPoints() + activity.getPoints());
//                        volunteerMapper.update(volunteer);
//                    }
//                }
//            }
        }
        applyMapper.update(apply);
    }

    public void delete(int id) {
        applyMapper.delete(id);
    }

    public void deleteBatch(List<Integer> ids) {
        applyMapper.deleteBatch(ids);
    }

    public Apply selectById(Integer Id) {
        Apply apply=applyMapper.selectById(Id);
        return apply;
    }

    public Apply selectByActivityAndVolunteer(Apply apply) {
        return applyMapper.getByActivityAndVolunteer(apply.getActivityId(),apply.getVolunteerId());
    }
}
