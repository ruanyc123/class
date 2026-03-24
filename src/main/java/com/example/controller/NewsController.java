package com.example.controller;

import com.example.common.Result;
import com.example.entity.News;
import com.example.service.NewsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/news")
public class NewsController {
    @Autowired private NewsService newsService;

    @PostMapping("/add")
    public Result add(@RequestBody News news){
        newsService.add(news);
        return Result.success();
    }

    @GetMapping("/selectPage")
    public Result selectPage(News news,
                             @RequestParam int pageNum,
                             @RequestParam int pageSize){
        return Result.success(newsService.selectPage(news,pageNum, pageSize));
    }


    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable int id){
        return Result.success(newsService.selectById(id));
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable int id){
        newsService.delete(id);
        return Result.success();
    }

    @DeleteMapping("/deleteBatch")
    public Result deleteBatch(@RequestBody List<Integer> ids){
        newsService.deleteBatch(ids);
        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestBody News news){
        newsService.update(news);
        return Result.success();
    }

    @GetMapping("/loadHotNews")
    public Result loadHotNews(){
        return Result.success(newsService.loadHotNews());
    }

    @GetMapping("/loadUpdateViewCount/{id}")
    public Result loadUpdateViewCount(@PathVariable Integer id){
        newsService.loadUpdateViewCount(id);
        return Result.success();
    }
}
