package com.example.controller;

import com.example.common.Result;
import com.example.entity.PostType;
import com.example.service.PostTypeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/postType")
public class PostTypeController {
    @Autowired private PostTypeService postTypeService;

    @PostMapping("/add")
    public Result add(@RequestBody PostType postType){
        postTypeService.add(postType);
        return Result.success();
    }

    @GetMapping("/selectPage")
    public Result selectPage(PostType postType,
                             @RequestParam int pageNum,
                             @RequestParam int pageSize){
        return Result.success(postTypeService.selectPage(postType,pageNum, pageSize));
    }

    @GetMapping("/selectAll")
    public Result selectAll(PostType postType){
        log.info("活动类型:{}", postType);
        return Result.success(postTypeService.selectAll(postType));
    }


    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable int id){
        return Result.success(postTypeService.selectById(id));
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable int id){
        postTypeService.delete(id);
        return Result.success();
    }

    @DeleteMapping("/deleteBatch")
    public Result deleteBatch(@RequestBody List<Integer> ids){
        postTypeService.deleteBatch(ids);
        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestBody PostType postType){
        postTypeService.update(postType);
        return Result.success();
    }
}
