package com.example.service;

import com.example.common.enums.RoleEnum;
import com.example.entity.Account;
import com.example.entity.Organizer;
import com.example.exception.CustomException;
import com.example.mapper.OrganizerMapper;
import com.example.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.List;

@Service
public class OrganizerService {
    @Autowired
    private OrganizerMapper organizerMapper;

    public void add(Organizer organizer) {
        Organizer a= organizerMapper.selectByUsername(organizer.getUsername());
        if(a!=null){
            throw new CustomException("500","用户已存在");
        }
        if(ObjectUtils.isEmpty(organizer.getPassword())){
            organizer.setPassword("123456");
        }
        if(ObjectUtils.isEmpty(organizer.getName())){
            organizer.setName(organizer.getUsername());
        }
        if(ObjectUtils.isEmpty(organizer.getAvatar())){
            organizer.setAvatar("http://localhost:9091/files/download/1749714038442-1721114905635-柴犬.jpeg");
        }
        organizer.setRole(RoleEnum.VOLUNTEER.name());
        organizerMapper.add(organizer);
    }

    public Organizer login(Account account) {
        Organizer organizer = organizerMapper.selectByUsername(account.getUsername());
        if (organizer == null) {
            throw new CustomException("500","用户不存在");
        } else if (!organizer.getPassword().equals(account.getPassword())) {
            throw new CustomException("500","用户名或密码错误");
        } else {
            String token = TokenUtils.createToken(organizer.getId() + "-" + organizer.getRole(), organizer.getPassword());
            organizer.setToken(token);
            return organizer;
        }
    }

    public PageInfo<Organizer> selectPage(Organizer organizer, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Organizer> organizers = organizerMapper.selectAll(organizer);
        return PageInfo.of(organizers);
    }

    public List<Organizer> selectAll(Organizer organizer) {
        return organizerMapper.selectAll(organizer);
    }

    public void update(Organizer organizer) {
        if(organizer.getStatus().equals("审核通过")){
            organizer.setRefuseReason("");
        }
        organizerMapper.update(organizer);
    }

    public void delete(int id) {
        organizerMapper.delete(id);
    }

    public void deleteBatch(List<Integer> ids) {
        organizerMapper.deleteBatch(ids);
    }

    public Organizer selectById(Integer userId) {
        return organizerMapper.selectById(userId);
    }
}
