package com.example.controller;


import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.example.common.Result;
import com.example.entity.Activity;
import com.example.entity.Apply;
import com.example.entity.Organizer;
import com.example.service.ActivityService;
import com.example.service.ApplyService;
import com.example.service.OrganizerService;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/organizer")
public class OrganizerController {

    @Autowired
    private OrganizerService organizerService;
    @Autowired
    private ApplyService applyService;
    @Autowired
    private ActivityService activityService;

    @PostMapping("/add")
    public Result add(@RequestBody Organizer organizer){
        organizerService.add(organizer);
        return Result.success();
    }

    @GetMapping("/selectPage")
    public Result selectPage(Organizer organizer,
                             @RequestParam int pageNum,
                             @RequestParam int pageSize){
        return Result.success(organizerService.selectPage(organizer,pageNum, pageSize));
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable int id){
        return Result.success(organizerService.selectById(id));
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable int id){
        organizerService.delete(id);
        return Result.success();
    }

    @DeleteMapping("/deleteBatch")
    public Result deleteBatch(@RequestBody List<Integer> ids){
        organizerService.deleteBatch(ids);
        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestBody Organizer organizer){
        organizerService.update(organizer);
        return Result.success();
    }

    @GetMapping("/line/{id}")
    public Result line(@PathVariable int id){
        Map<String,Object> lineData=new HashMap<>();
        //获取最近7天日期(x轴)
        Date now=new Date();
        Date before7= DateUtils.addDays(now,-7);
        List<String> dateList= DateUtil.rangeToList(before7,now, DateField.DAY_OF_MONTH)
                .stream()
                .map(DateUtil::formatDate)
                .toList();
        lineData.put("x",dateList);

        //获取组织者活动列表Id
        Activity activity=new Activity();
        activity.setOrganizerId(id);
        List<Activity> activitys=activityService.selectAll(activity);
        List<Integer> activityIds= activitys.stream().map(Activity::getId).toList();

        //获取组织者的活动报名申请数量
        List<Apply> applies=applyService.selectAll(new Apply());
        List<Long> countList=new ArrayList<>();
        for(String date:dateList){
            long count=applies.stream().filter(
                    apply->activityIds.contains(apply.getActivityId())
                            && apply.getTime().contains(date)&&!apply.getStatus().equals("已取消")
                            &&!apply.getStatus().equals("已拒绝")&&ObjectUtil.isNotEmpty(apply.getTime())
            ).count();
            countList.add(count);
        }
        lineData.put("y",countList);
        return Result.success(lineData);
    }
}
