package com.example.service;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.example.common.enums.RoleEnum;
import com.example.entity.Account;
import com.example.entity.CheckIn;
import com.example.exception.CustomException;
import com.example.mapper.CheckInMapper;
import com.example.mapper.VolunteerMapper;
import com.example.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
public class CheckInService {
    @Autowired
    private CheckInMapper checkInMapper;
    @Autowired
    private VolunteerMapper volunteerMapper;
    public void add(CheckIn checkIn) {
        CheckIn checkIn1 =checkInMapper.selectByActivityIdAndVolunteerIdAndSignIn(checkIn.getActivityId(), checkIn.getVolunteerId(),checkIn.getSignInTime());
        if(ObjectUtils.isEmpty(checkIn1)){
            checkIn.setStatus("待签退");
            checkInMapper.add(checkIn);
        }else if(checkIn1.getCheckInStatus().equals("已签到")&&checkIn.getCheckInStatus().equals("已签退")){
            checkIn1.setCheckInStatus("已签退");
            checkIn1.setSignOutTime(checkIn.getSignOutTime());
            checkIn1.setStatus("待认证");
            checkIn1.setHours(calculateHours(checkIn1.getSignInTime(),checkIn.getSignOutTime()));
            checkInMapper.update(checkIn1);
        }else if(checkIn1.getCheckInStatus().equals("已签退")){
            throw new CustomException("500","您已签退！");
        } else if (checkIn1.getCheckInStatus().equals("已签到")&&checkIn.getCheckInStatus().equals("已签到")) {
            throw new CustomException("500","您已签到，请参加完活动后签退！");
        }

    }


    public PageInfo<CheckIn> selectPage(CheckIn checkIn, int pageNum, int pageSize) {
        Account currentUser = TokenUtils.getCurrentUser();
        if (RoleEnum.VOLUNTEER.name().equals(currentUser.getRole())) {
            checkIn.setVolunteerId(currentUser.getId());
        }
        if (RoleEnum.ORGANIZER.name().equals(currentUser.getRole())) {
            checkIn.setOrganizerId(currentUser.getId());
        }
        PageHelper.startPage(pageNum, pageSize);
        List<CheckIn> checkIns = checkInMapper.selectAll(checkIn);
        return PageInfo.of(checkIns);
    }

    public void update(CheckIn checkIn) {
        if(checkIn.getStatus().equals("已认证")){
            checkIn.setReason("");
        } else if (checkIn.getStatus().equals("异常")) {
            checkIn.setReason("记录异常");
        }
        checkInMapper.update(checkIn);
    }

    public void delete(int id) {
        checkInMapper.delete(id);
    }

    public void deleteBatch(List<Integer> ids) {
        checkInMapper.deleteBatch(ids);
    }

    public CheckIn selectById(Integer userId) {
        return checkInMapper.selectById(userId);
    }

    public List<CheckIn> selectAll(CheckIn checkIn) {
        return checkInMapper.selectAll(checkIn);
    }

    /**
     * 执行签到/签退
     * @param activityId 活动 ID
     * @param userId 用户 ID
     * @param type 类型（signIn/signOut）
     * @return 是否成功
     */
    public boolean performCheckIn(Long activityId, String userId, String type) {
        try {
            // 检查是否已经存在签到记录
            CheckIn existingCheckIn = checkInMapper.findByActivityIdAndVolunteerId(activityId, Integer.valueOf(userId));

            String currentTime = DateUtil.now();

            if ("signIn".equals(type)) {
                // 签到逻辑
                if (existingCheckIn != null && existingCheckIn.getSignInTime() != null) {
                    log.warn("用户 {} 已经签到过活动 {}", userId, activityId);
                    return false; // 已经签到过了
                }

                if (existingCheckIn == null) {
                    existingCheckIn = new CheckIn();
                    existingCheckIn.setActivityId(activityId.intValue());
                    existingCheckIn.setVolunteerId(Integer.valueOf(userId));
                    existingCheckIn.setCheckInStatus("已签到");
                    existingCheckIn.setStatus("待认证");
                }

                existingCheckIn.setSignInTime(currentTime);

            } else if ("signOut".equals(type)) {
                // 签退逻辑
                if (existingCheckIn == null || existingCheckIn.getSignInTime() == null) {
                    log.warn("用户 {} 未签到，不能签退", userId, activityId);
                    return false; // 未签到不能签退
                }

                existingCheckIn.setSignOutTime(currentTime);
                existingCheckIn.setCheckInStatus("已签退");

                // 计算工时（小时）
                if (existingCheckIn.getSignInTime() != null) {
                    BigDecimal hours = calculateHours(existingCheckIn.getSignInTime(), currentTime);
                    existingCheckIn.setHours(hours);
                }
            }

            // 保存或更新
            if (existingCheckIn.getId() == null) {
                checkInMapper.add(existingCheckIn);
            } else {
                checkInMapper.update(existingCheckIn);
            }

            log.info("用户 {} 在活动 {} 执行{}成功", userId, activityId,
                    "signIn".equals(type) ? "签到" : "签退");
            return true;

        } catch (Exception e) {
            log.error("执行签到/签退失败：{}", e.getMessage());
            return false;
        }
    }

    //计算时长
    private BigDecimal calculateHours(String startTime, String endTime) {
        if(startTime == null || endTime == null){
            return BigDecimal.ZERO;
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime start = LocalDateTime.parse(startTime, formatter);
        LocalDateTime end = LocalDateTime.parse(endTime, formatter);
        long minutes = Duration.between(start, end).toMinutes();

        // 计算小时数,setScale(1, RoundingMode.HALF_UP): 保留一位小数，四舍五入
        return BigDecimal.valueOf(minutes / 60.0).setScale(1, RoundingMode.HALF_UP);
    }


}
