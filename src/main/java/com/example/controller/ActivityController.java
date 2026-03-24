package com.example.controller;

import com.example.common.Result;
import com.example.entity.Activity;
import com.example.service.ActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/activity")
public class ActivityController {
    @Autowired private ActivityService activityService;

    @PostMapping("/add")
    public Result add(@RequestBody Activity activity){
        activityService.add(activity);
        return Result.success();
    }

    @GetMapping("/selectPage")
    public Result selectPage(Activity activity,
                             @RequestParam int pageNum,
                             @RequestParam int pageSize){
        return Result.success(activityService.selectPage(activity,pageNum, pageSize));
    }


    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable int id){
        return Result.success(activityService.selectById(id));
    }


    @GetMapping("/selectAll")
    public Result selectAll(Activity activity){
        return Result.success(activityService.selectAll(activity));
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable int id){
        activityService.delete(id);
        return Result.success();
    }

    @DeleteMapping("/deleteBatch")
    public Result deleteBatch(@RequestBody List<Integer> ids){
        activityService.deleteBatch(ids);
        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestBody Activity activity){
        activityService.update(activity);
        return Result.success();
    }
}
