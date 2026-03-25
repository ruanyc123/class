package com.example.controller;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.example.common.Result;
import com.example.entity.*;
import com.example.service.*;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Slf4j
@RestController
public class WebController {
    @Autowired
    private AdminService adminService;
    @Autowired
    private VolunteerService volunteerService;
    @Autowired
    private OrganizerService organizerService;
    @Autowired
    private ActivityService activityService;
    @Autowired
    private PostsService postsService;
    @Autowired
    private OrdersService ordersService;
    @Autowired
    private ApplyService applyService;
    @Autowired
    private ActivityTypeService activityTypeService;
    @Autowired
    private PostTypeService postTypeService;

    @GetMapping("/")
    public Result hellow(){
        return Result.success("hello world");
    }

    @PostMapping("/login")
    public Result login(@RequestBody Account account){
        if(account.getRole().equals("ADMIN")){
            account=adminService.login(account);
        }
        if(account.getRole().equals("ORGANIZER")){
            account= organizerService.login(account);
        }
        if(account.getRole().equals("VOLUNTEER")){
            account=volunteerService.login(account);
        }
        log.info("token:{}", account.getToken());
        return Result.success(account);
    }

    @PostMapping("/register")
    public Result register(@RequestBody Account account){
        log.info("account:{}", account);
        if(account.getRole().equals("ADMIN")){
            adminService.add((Admin) account);
        }
        if(account.getRole().equals("VOLUNTEER")){
            Volunteer volunteer=new Volunteer();
            BeanUtils.copyProperties(account,volunteer);
            volunteerService.add(volunteer);
        }
        if(account.getRole().equals("ORGANIZER")){
            Organizer organizer=new Organizer();
            BeanUtils.copyProperties(account,organizer);
            organizerService.add(organizer);
        }
        return Result.success();
    }

    @GetMapping("/count")
    public Result count(){
        List<Activity> activityList= activityService.selectAll(null);
        Map<String,Integer> countMap=new HashMap<>();
        countMap.put("activityCount",activityList.size());

        List<Volunteer> volunteerList=volunteerService.selectAll(null);
        countMap.put("volunteerCount",volunteerList.size());

        List<Posts> postsList=postsService.selectAll(null);
        countMap.put("postsCount",postsList.size());

        List<Orders> ordersList=ordersService.selectAll(null);
        countMap.put("ordersCount",ordersList.size());
        return Result.success(countMap);
    }

    @GetMapping("/line")
    public Result line(){
        List<Apply> applyList= applyService.selectAll(null);
        Map<String,Object> countMap=new HashMap<>();
        Date date=new Date();
        DateTime startTime = DateUtil.offsetDay(date, -7);
        List<String> dateList=DateUtil.rangeToList(startTime,date, DateField.DAY_OF_MONTH)
                .stream()
                .map(DateUtil::formatDate)
                .toList();
        countMap.put("x",dateList);
        List< Long> countList=new java.util.ArrayList<>();
        for(String day:dateList){
            Long count=applyList.stream().filter(
                    apply -> !apply.getStatus().equals("已取消")&&!apply.getStatus().equals("已拒绝")
                            && ObjectUtil.isNotEmpty(apply.getTime())&&apply.getTime().contains(day)).count();
            countList.add(count);
        }
        countMap.put("y",countList);
        return Result.success(countMap);
    }

    @GetMapping("/pie")
    public Result pie(){
        List<Activity> activityList= activityService.selectAll(null);
        List<ActivityType> activityTypeList= activityTypeService.selectAll(null);
        List<String> activityTypeNameList=activityTypeList.stream().map(ActivityType::getName).toList();
        List<Map<String,Object>> result=new ArrayList<>();
        for(String activityTypeName:activityTypeNameList){
            Map<String,Object> countMap=new HashMap<>();
            Long count=activityList.stream().filter(
                    activity -> activity.getActivityTypeName().equals(activityTypeName)).count();
            countMap.put("name",activityTypeName);
            countMap.put("value",count);
            result.add(countMap);
        }
        return Result.success(result);
    }

    @GetMapping("/bar")
    public Result bar(){
        List<Posts> postsList= postsService.selectAll(null);
        List<PostType> postTypeList= postTypeService.selectAll(null);
        List<String> postTypeNameList=postTypeList.stream().map(PostType::getName).toList();
        Map<String, Object> map=new HashMap<>();
        map.put("x",postTypeNameList);
        List<Long> countList=new ArrayList<>();
        for(PostType postType:postTypeList){
            Long count=postsList.stream().filter(
                    posts -> posts.getPostTypeName().equals(postType.getName())).count();
            countList.add(count);
        }
        map.put("y",countList);
        return Result.success(map);
    }

    @PostMapping("/weChat")
    public Result weChat(@RequestBody WechatLoginDTO wechatLoginDTO){
        log.info("wechatLoginDTO:{}", wechatLoginDTO);
        Volunteer volunteer=volunteerService.weChat(wechatLoginDTO.getCode());
        log.info("volunteer:{}", volunteer);
        return Result.success(volunteer);
    }
}
