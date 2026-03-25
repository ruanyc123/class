package com.example.controller;

import com.example.common.Result;
import com.example.entity.Apply;

import com.example.service.ApplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/apply")
public class ApplyController {
    @Autowired private ApplyService applyService;

    @PostMapping("/add")
    public Result add(@RequestBody Apply apply){
        applyService.add(apply);
        return Result.success();
    }

    @GetMapping("/selectPage")
    public Result selectPage(Apply apply,
                             @RequestParam int pageNum,
                             @RequestParam int pageSize){
        return Result.success(applyService.selectPage(apply,pageNum, pageSize));
    }


    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable int id){
        return Result.success(applyService.selectById(id));
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable int id){
        applyService.delete(id);
        return Result.success();
    }

    @DeleteMapping("/deleteBatch")
    public Result deleteBatch(@RequestBody List<Integer> ids){
        applyService.deleteBatch(ids);
        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestBody Apply apply){
        applyService.update(apply);
        return Result.success();
    }

    @GetMapping("/getByVolunteerAndActivity")
    public Result getByVolunteerAndActivity(Apply  apply){
        return Result.success(applyService.selectByActivityAndVolunteer(apply));
    }
}
