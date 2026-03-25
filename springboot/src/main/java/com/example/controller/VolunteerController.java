package com.example.controller;


import com.example.common.Result;
import com.example.entity.Volunteer;
import com.example.service.VolunteerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/volunteer")
public class VolunteerController {

    @Autowired
    private VolunteerService VolunteerService;


    @PostMapping("/add")
    public Result add(@RequestBody Volunteer Volunteer){
        VolunteerService.add(Volunteer);
        return Result.success();
    }

    @GetMapping("/selectPage")
    public Result selectPage(Volunteer Volunteer,
                             @RequestParam int pageNum,
                             @RequestParam int pageSize){
        return Result.success(VolunteerService.selectPage(Volunteer,pageNum, pageSize));
    }


    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable int id){
        VolunteerService.delete(id);
        return Result.success();
    }

    @DeleteMapping("/deleteBatch")
    public Result deleteBatch(@RequestBody List<Integer> ids){
        VolunteerService.deleteBatch(ids);
        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestBody Volunteer Volunteer){
        VolunteerService.update(Volunteer);
        return Result.success();
    }



}
