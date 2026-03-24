package com.example.job;

import cn.hutool.core.date.DateUtil;
import com.example.entity.Activity;
import com.example.entity.CheckIn;
import com.example.mapper.VolunteerMapper;
import com.example.service.ActivityService;
import com.example.service.CheckInService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@Slf4j
public class ScheduledJob {

    @Autowired
    private VolunteerMapper volunteerMapper;
    @Autowired
    private CheckInService checkInService;
    @Autowired
    private ActivityService activityService;

    @Scheduled(cron = "0 0 2 * * ?")
    public void ScheduledTask(){
        log.info("开始更新志愿者工时");
        volunteerMapper.updateHours();
        log.info("更新完成");

        log.info("开始检测工时异常");
        CheckIn checkIn=new CheckIn();
        List<CheckIn> checkIns=checkInService.selectAll(checkIn);
        for (CheckIn checkIn1:checkIns){
            if(checkIn1.getStatus().equals("待签退")){
                Activity activity=activityService.selectById(checkIn1.getActivityId());
                if(checkIn1.getSignOutTime().isEmpty()&&activity.getEndTime().compareTo(DateUtil.now())<0){
                    checkIn1.setStatus("异常");
                    checkIn1.setReason("签退时间已过，未进行签退");
                    checkInService.update(checkIn1);
                }
            }else if(checkIn1.getStatus().equals("待认证")){
                if(checkIn1.getHours()==null) {
                    checkIn1.setStatus("异常");
                    checkIn1.setReason("工时为空，请检查");
                    checkInService.update(checkIn1);
                }else if(checkIn1.getHours().compareTo(BigDecimal.ZERO)<=0){
                    checkIn1.setStatus("异常");
                    checkIn1.setReason("工时小于0，请检查");
                    checkInService.update(checkIn1);
                }else if(checkIn1.getHours().compareTo(new BigDecimal("24"))>0){
                    checkIn1.setStatus("异常");
                    checkIn1.setReason("本次工时大于24小时，请检查");
                    checkInService.update(checkIn1);
                }
            }
        }
        log.info("检测完成");
    }
}
