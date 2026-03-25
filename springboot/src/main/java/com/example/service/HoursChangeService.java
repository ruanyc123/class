package com.example.service;

import cn.hutool.core.date.DateUtil;
import com.example.common.enums.RoleEnum;
import com.example.entity.Account;
import com.example.entity.CheckIn;
import com.example.entity.HoursChange;
import com.example.exception.CustomException;
import com.example.mapper.CheckInMapper;
import com.example.mapper.HoursChangeMapper;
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
public class HoursChangeService {
    @Autowired
    private HoursChangeMapper hoursChangeMapper;
    @Autowired
    private CheckInMapper checkInMapper;

    public void add(HoursChange hoursChange) {
        hoursChange.setStatus("待处理");
        hoursChangeMapper.add(hoursChange);
    }


    public PageInfo<HoursChange> selectPage(HoursChange hoursChange, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<HoursChange> hoursChanges = hoursChangeMapper.selectAll(hoursChange);
        return PageInfo.of(hoursChanges);
    }

    public void update(HoursChange hoursChange) {
        CheckIn checkIn = checkInMapper.selectById(hoursChange.getCheckInId());
        if(hoursChange.getStatus().equals("已处理")){
            hoursChangeMapper.update(hoursChange);
            checkIn.setStatus("已认证");
            checkIn.setHours(hoursChange.getNewHours());
            checkIn.setReason("");
            checkIn.setSignInTime(hoursChange.getSignInTime());
            checkIn.setSignOutTime(hoursChange.getSignOutTime());
            checkInMapper.update(checkIn);
        }
        checkIn.setReason(hoursChange.getRefuseReason());
        checkInMapper.update(checkIn);
        hoursChangeMapper.update(hoursChange);
    }

    public void delete(int id) {
        hoursChangeMapper.delete(id);
    }

    public void deleteBatch(List<Integer> ids) {
        hoursChangeMapper.deleteBatch(ids);
    }

    public HoursChange selectById(Integer userId) {
        return hoursChangeMapper.selectById(userId);
    }

    public List<HoursChange> selectAll(HoursChange hoursChange) {
        return hoursChangeMapper.selectAll(hoursChange);
    }


}
