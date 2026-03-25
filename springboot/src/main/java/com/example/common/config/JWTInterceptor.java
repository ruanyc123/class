package com.example.common.config;

import cn.hutool.core.util.ObjectUtil;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.example.common.Constants;
import com.example.common.enums.ResultCodeEnum;
import com.example.common.enums.RoleEnum;
import com.example.entity.Account;
import com.example.entity.Organizer;
import com.example.exception.CustomException;
import com.example.service.AdminService;
import com.example.service.OrganizerService;
import com.example.service.VolunteerService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * JWT拦截器
 */
@Slf4j
@Component
public class JWTInterceptor implements HandlerInterceptor {

    @Resource
    private AdminService adminService;

    @Resource
    private VolunteerService volunteerService;

    @Resource
    private OrganizerService organizerService;
    @Override
//    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
//        // 1. 从http请求标头里面拿到token
//        String token = request.getHeader(Constants.TOKEN);
//        if (ObjectUtil.isNull(token)) {
//            // 如果没拿到，那么再从请求参数里拿一次
//            token=request.getParameter(Constants.TOKEN);
//        }
//        // 2. 开始执行认证
//        if (ObjectUtil.isNull(token)) {
//            throw new CustomException(ResultCodeEnum.TOKEN_INVALID_ERROR);
//        }
//        Account account = null;
//        try {
//            String audience = JWT.decode(token).getAudience().get(0);
//            String userId = audience.split("-")[0];
//            String role = audience.split("-")[1];
//            // 根据用户角色判断用户属于哪个数据库表 然后查询用户数据
//            if (RoleEnum.ADMIN.name().equals(role)) {
//                account = adminService.selectById(Integer.valueOf(userId));
//            }
//            if (RoleEnum.VOLUNTEER.name().equals(role)) {
//                account = volunteerService.selectById(Integer.valueOf(userId));
//            }
//            if (RoleEnum.ORGANIZER.name().equals(role)) {
//                account = organizerService.selectById(Integer.valueOf(userId));
//            }
//        } catch (Exception e) {
//            throw new CustomException(ResultCodeEnum.TOKEN_CHECK_ERROR);//token验证失败
//        }
//        // 根据token里面携带的用户ID去对应的角色表查询  没查到 所有报了这个“用户不存在”错误
//        if (ObjectUtil.isNull(account)) {
//            // 用户不存在
//            throw new CustomException(ResultCodeEnum.TOKEN_CHECK_ERROR);
//        }
//        try {
//            // 通过用户的密码作为密钥再次验证token的合法性
//            log.info("用户密码：{}", account.getPassword());
//            JWTVerifier jwtVerifier = JWT.require(Algorithm.HMAC256(account.getPassword())).build();
//            jwtVerifier.verify(token);  // 验证token
//        } catch (JWTVerificationException e) {
//            // 用户不存在
//            throw new CustomException(ResultCodeEnum.TOKEN_CHECK_ERROR);
//        }
//        return true;
//    }
//
//}
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String token = request.getHeader(Constants.TOKEN);
        if (ObjectUtil.isNull(token)) {
            token = request.getParameter(Constants.TOKEN);
        }

        System.out.println("请求URL: " + request.getRequestURI());
        System.out.println("获取到的Token: " + token);

        if (ObjectUtil.isNull(token)) {
            System.out.println("Token为空");
            throw new CustomException(ResultCodeEnum.TOKEN_INVALID_ERROR);
        }

        Account account = null;
        try {
            String audience = JWT.decode(token).getAudience().get(0);
            String userId = audience.split("-")[0];
            String role = audience.split("-")[1];

            System.out.println("解析出的用户ID: " + userId + ", 角色: " + role);

            // 根据角色查询用户
            if (RoleEnum.ADMIN.name().equals(role)) {
                account = adminService.selectById(Integer.valueOf(userId));
            } else if (RoleEnum.VOLUNTEER.name().equals(role)) {
                account = volunteerService.selectById(Integer.valueOf(userId));
            } else if (RoleEnum.ORGANIZER.name().equals(role)) {
                account = organizerService.selectById(Integer.valueOf(userId));
            }

            System.out.println("查询到的用户: " + account);

        } catch (Exception e) {
            System.out.println("解析Token异常: " + e.getMessage());
            throw new CustomException(ResultCodeEnum.TOKEN_CHECK_ERROR);
        }

        if (ObjectUtil.isNull(account)) {
            System.out.println("用户不存在");
            throw new CustomException(ResultCodeEnum.TOKEN_CHECK_ERROR);
        }

        try {
            // 关键修复：使用用户密码作为密钥验证（与生成token时一致）
            JWTVerifier jwtVerifier = JWT.require(Algorithm.HMAC256(account.getPassword())).build();
            jwtVerifier.verify(token);
            System.out.println("Token验证成功 - 使用用户密码作为密钥");
        } catch (JWTVerificationException e) {
            System.out.println("Token验证失败: " + e.getMessage());
            System.out.println("使用的密码: " + account.getPassword());
            throw new CustomException(ResultCodeEnum.TOKEN_CHECK_ERROR);
        }

        return true;
    }
}
