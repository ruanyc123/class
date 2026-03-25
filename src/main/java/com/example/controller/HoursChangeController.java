package com.example.controller;

import com.example.common.Result;

import com.example.entity.HoursChange;
import com.example.service.HoursChangeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/hoursChange")
public class HoursChangeController {
    @Autowired private HoursChangeService hoursChangeService;

    @PostMapping("/add")
    public Result add(@RequestBody HoursChange hoursChange){
        hoursChangeService.add(hoursChange);
        return Result.success();
    }

    @GetMapping("/selectPage")
    public Result selectPage(HoursChange hoursChange,
                             @RequestParam int pageNum,
                             @RequestParam int pageSize){
        return Result.success(hoursChangeService.selectPage(hoursChange,pageNum, pageSize));
    }


    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable int id){
        return Result.success(hoursChangeService.selectById(id));
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable int id){
        hoursChangeService.delete(id);
        return Result.success();
    }

    @DeleteMapping("/deleteBatch")
    public Result deleteBatch(@RequestBody List<Integer> ids){
        hoursChangeService.deleteBatch(ids);
        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestBody HoursChange hoursChange){
        hoursChangeService.update(hoursChange);
        return Result.success();
    }
}
