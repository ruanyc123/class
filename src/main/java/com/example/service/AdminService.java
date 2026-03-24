package com.example.service;

import com.example.common.Result;
import com.example.common.enums.RoleEnum;
import com.example.entity.Account;
import com.example.entity.Admin;
import com.example.exception.CustomException;
import com.example.mapper.AdminMapper;
import com.example.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.el.parser.Token;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.List;

@Slf4j
@Service
public class AdminService {
    @Autowired
    private AdminMapper adminMapper;
    public void add(Admin admin) {
        Admin a=adminMapper.selectByUsername(admin.getUsername());
        if(a!=null){
            throw new RuntimeException("用户名已存在");
        }
        if(ObjectUtils.isEmpty(admin.getPassword())){
            admin.setPassword("123456");
        }
        if(ObjectUtils.isEmpty(admin.getName())){
            admin.setName(admin.getUsername());
        }
        if(ObjectUtils.isEmpty(admin.getAvatar())){
            admin.setAvatar("http://localhost:9091/files/download/1749714038442-1721114905635-柴犬.jpeg");
        }
        admin.setRole(RoleEnum.ADMIN.name());
        adminMapper.add(admin);
    }

    public Admin login(Account  account) {
        Admin admin = adminMapper.selectByUsername(account.getUsername());
        if (ObjectUtils.isEmpty(admin)) {
            throw new CustomException("500","用户不存在");
        } else if (!admin.getPassword().equals(account.getPassword())) {
            throw new CustomException("500","用户名或密码错误");
        } else {
            String token = TokenUtils.createToken(admin.getId() + "-" + admin.getRole(), admin.getPassword());
            admin.setToken(token);
            return admin;
        }
    }

    public PageInfo<Admin> selectPage(Admin admin, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Admin> admins = adminMapper.selectAll(admin);
        return PageInfo.of(admins);
    }

    public void update(Admin admin) {
        adminMapper.update(admin);
    }

    public void delete(int id) {
        adminMapper.delete(id);
    }

    public void deleteBatch(List<Integer> ids) {
        adminMapper.deleteBatch(ids);
    }

    public Account selectById(Integer userId) {
        return adminMapper.selectById(userId);
    }
}
