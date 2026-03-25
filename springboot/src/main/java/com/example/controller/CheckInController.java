package com.example.controller;

import com.example.common.Result;
import com.example.entity.CheckIn;
import com.example.service.CheckInService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/checkIn")
public class CheckInController {
    @Autowired private CheckInService checkInService;

    @PostMapping("/add")
    public Result add(@RequestBody CheckIn checkIn){
        checkInService.add(checkIn);
        return Result.success();
    }

    @GetMapping("/selectPage")
    public Result selectPage(CheckIn checkIn,
                             @RequestParam int pageNum,
                             @RequestParam int pageSize){
        return Result.success(checkInService.selectPage(checkIn,pageNum, pageSize));
    }


    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable int id){
        return Result.success(checkInService.selectById(id));
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable int id){
        checkInService.delete(id);
        return Result.success();
    }

    @DeleteMapping("/deleteBatch")
    public Result deleteBatch(@RequestBody List<Integer> ids){
        checkInService.deleteBatch(ids);
        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestBody CheckIn checkIn){
        checkInService.update(checkIn);
        return Result.success();
    }
}
