package com.example.service;

import com.example.common.enums.RoleEnum;
import com.example.entity.Account;
import com.example.entity.Volunteer;
import com.example.exception.CustomException;
import com.example.mapper.VolunteerMapper;
import com.example.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.math.BigDecimal;
import java.util.List;

@Service
public class VolunteerService {
    @Autowired
    private VolunteerMapper volunteerMapper;

    public void add(Volunteer volunteer) {
        Volunteer a= volunteerMapper.selectByUsername(volunteer.getUsername());
        if(a!=null){
            throw new RuntimeException("用户名已存在");
        }
        if(ObjectUtils.isEmpty(volunteer.getPassword())){
            volunteer.setPassword("123456");
        }
        if(ObjectUtils.isEmpty(volunteer.getName())){
            volunteer.setName(volunteer.getUsername());
        }
        if(ObjectUtils.isEmpty(volunteer.getAvatar())){
            volunteer.setAvatar("http://localhost:9091/files/download/1749714038442-1721114905635-柴犬.jpeg");
        }
        if(ObjectUtils.isEmpty(volunteer.getPoints())){
            volunteer.setPoints(0);
        }
        if(ObjectUtils.isEmpty(volunteer.getHours())){
            volunteer.setHours(BigDecimal.ZERO);
        }
        volunteer.setRole(RoleEnum.VOLUNTEER.name());
        volunteerMapper.add(volunteer);
    }

    public Volunteer login(Account account) {
        Volunteer volunteer = volunteerMapper.selectByUsername(account.getUsername());
        if (volunteer == null) {
            throw new CustomException("500","用户不存在");
        } else if (!volunteer.getPassword().equals(account.getPassword())) {
            throw new CustomException("500","用户名或密码错误");
        } else {
            String token = TokenUtils.createToken(volunteer.getId() + "-" + volunteer.getRole(), volunteer.getPassword());
            volunteer.setToken(token);
            return volunteer;
        }
    }

    public Volunteer weChat(String openId) {

        Volunteer volunteer1 = volunteerMapper.selectByOpenId(openId);
        if (volunteer1 == null) {
            volunteer1 = new Volunteer();
            volunteer1.setOpenId(openId);
            volunteer1.setUsername("志愿者_" + openId.substring(openId.length() - 6));
            volunteer1.setRole("VOLUNTEER");
            volunteer1.setStatus("待审核");
            volunteer1.setPassword("123456");
            volunteer1.setAvatar("http://localhost:9091/files/download/1749714038442-1721114905635-柴犬.jpeg");
            volunteer1.setName(volunteer1.getUsername());
            volunteer1.setPoints(0);
            volunteer1.setHours(BigDecimal.ZERO);

            // 保存到数据库
            volunteerMapper.add(volunteer1);
        }
        Volunteer volunteer2 = volunteerMapper.selectByOpenId(openId);
        String token = TokenUtils.createToken(volunteer2.getId() + "-" + volunteer2.getRole(), volunteer2.getPassword());
        volunteer2.setToken(token);
        return volunteer2;
    }

    public PageInfo<Volunteer> selectPage(Volunteer volunteer, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Volunteer> volunteers = volunteerMapper.selectAll(volunteer);
        return PageInfo.of(volunteers);
    }


    public List<Volunteer> selectAll(Volunteer volunteer) {
        return volunteerMapper.selectAll(volunteer);
    }

    public void update(Volunteer volunteer) {
        if(volunteer.getStatus().equals("审核通过")){
            volunteer.setRefuseReason("");
        }
        volunteerMapper.update(volunteer);
    }

    public void delete(int id) { volunteerMapper.delete(id); }

    public void deleteBatch(List<Integer> ids) { volunteerMapper.deleteBatch(ids); }

    public Account selectById(Integer userId) {
        return volunteerMapper.selectById(userId);
    }
}
