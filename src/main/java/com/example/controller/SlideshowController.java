package com.example.controller;


import com.example.common.Result;
import com.example.entity.Slideshow;

import com.example.service.SlideshowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/slideshow")
public class SlideshowController {

    @Autowired
    private SlideshowService slideshowService;
    @PostMapping("/add")
    public Result add(@RequestBody Slideshow slideshow) {
        slideshowService.add(slideshow);
        return Result.success();
    }

    @GetMapping("/selectPage")
    public Result selectPage(Slideshow slideshow,
                             @RequestParam int pageNum,
                             @RequestParam int pageSize){
        return Result.success(slideshowService.selectPage(slideshow,pageNum, pageSize));
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable int id){
        return Result.success(slideshowService.selectById(id));
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable int id){
        slideshowService.delete(id);
        return Result.success();
    }

    @DeleteMapping("/deleteBatch")
    public Result deleteBatch(@RequestBody List<Integer> ids){
        slideshowService.deleteBatch(ids);
        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestBody Slideshow slideshow){
        slideshowService.update(slideshow);
        return Result.success();
    }

    @GetMapping("/selectAll")
    public Result selectAll(Slideshow slideshow){
        return Result.success(slideshowService.selectAll(slideshow));
    }
}
