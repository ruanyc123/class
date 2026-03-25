package com.example.controller;

import com.example.common.Result;
import com.example.entity.Comment;
import com.example.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/comment")
public class CommentController {
    @Autowired private CommentService commentService;

    @PostMapping("/add")
    public Result add(@RequestBody Comment comment){
        commentService.add(comment);
        return Result.success();
    }

    @GetMapping("/selectPage")
    public Result selectPage(Comment comment,
                             @RequestParam int pageNum,
                             @RequestParam int pageSize){
        return Result.success(commentService.selectPage(comment,pageNum, pageSize));
    }


    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable int id){
        return Result.success(commentService.selectById(id));
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable int id){
        commentService.delete(id);
        return Result.success();
    }

    @DeleteMapping("/deleteBatch")
    public Result deleteBatch(@RequestBody List<Integer> ids){
        commentService.deleteBatch(ids);
        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestBody Comment comment){
        commentService.update(comment);
        return Result.success();
    }

    @GetMapping("/selectAll")
    public Result selectAll(Comment comment){
        return Result.success(commentService.selectAll(comment));
    }

    @GetMapping("/loadCommentLength")
    public Result loadCommentLength(Comment  comment){
        List< Comment> comments = commentService.selectAll(comment);
        return Result.success(comments.size());
    }
}
