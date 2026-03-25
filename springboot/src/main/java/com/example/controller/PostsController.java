package com.example.controller;

import com.example.common.Result;
import com.example.entity.Posts;
import com.example.service.PostsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/posts")
public class PostsController {
    @Autowired private PostsService postsService;

    @PostMapping("/add")
    public Result add(@RequestBody Posts posts){
        postsService.add(posts);
        return Result.success();
    }

    @GetMapping("/selectPage")
    public Result selectPage(Posts posts,
                             @RequestParam int pageNum,
                             @RequestParam int pageSize){
        return Result.success(postsService.selectPage(posts,pageNum, pageSize));
    }


    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable int id){
        return Result.success(postsService.selectById(id));
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable int id){
        postsService.delete(id);
        return Result.success();
    }

    @DeleteMapping("/deleteBatch")
    public Result deleteBatch(@RequestBody List<Integer> ids){
        postsService.deleteBatch(ids);
        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestBody Posts posts){
        postsService.update(posts);
        return Result.success();
    }

    @GetMapping("/selectAll")
    public Result selectAll(@RequestBody Posts posts){
        return Result.success(postsService.selectAll(posts));
    }

    @GetMapping("/loadHotPosts")
    public Result loadHotPosts(){
        return Result.success(postsService.loadHotPosts());
    }

    @GetMapping("/loadUpdateViewCount/{id}")
    public Result loadUpdateViewCount(@PathVariable int id){
        postsService.loadUpdateViewCount(id);
        return Result.success();
    }
}
