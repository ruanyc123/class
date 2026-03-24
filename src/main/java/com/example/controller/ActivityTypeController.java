package com.example.controller;

import com.example.common.Result;
import com.example.entity.ActivityType;
import com.example.service.ActivityTypeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@Slf4j
@RestController
@RequestMapping("/activityType")
public class ActivityTypeController {
    @Autowired private ActivityTypeService activityTypeService;

    @PostMapping("/add")
    public Result add(@RequestBody ActivityType activityType){
        activityTypeService.add(activityType);
        return Result.success();
    }

    @GetMapping("/selectPage")
    public Result selectPage(ActivityType activityType,
                             @RequestParam int pageNum,
                             @RequestParam int pageSize){
        return Result.success(activityTypeService.selectPage(activityType,pageNum, pageSize));
    }

    @GetMapping("/selectAll")
    public Result selectAll(ActivityType activityType){
        log.info("活动类型:{}", activityType);
        return Result.success(activityTypeService.selectAll(activityType));
    }


    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable int id){
        return Result.success(activityTypeService.selectById(id));
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable int id){
        activityTypeService.delete(id);
        return Result.success();
    }

    @DeleteMapping("/deleteBatch")
    public Result deleteBatch(@RequestBody List<Integer> ids){
        activityTypeService.deleteBatch(ids);
        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestBody ActivityType activityType){
        activityTypeService.update(activityType);
        return Result.success();
    }
}
