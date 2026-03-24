package com.example.controller;


import com.example.common.Result;
import com.example.entity.Notice;
import com.example.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notice")
public class NoticeController {

    @Autowired
    private NoticeService noticeService;
    @PostMapping("/add")
    public Result add(@RequestBody Notice notice) {
        noticeService.add(notice);
        return Result.success();
    }

    @GetMapping("/selectPage")
    public Result selectPage(Notice notice,
                             @RequestParam int pageNum,
                             @RequestParam int pageSize){
        return Result.success(noticeService.selectPage(notice,pageNum, pageSize));
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable int id){
        return Result.success(noticeService.selectById(id));
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable int id){
        noticeService.delete(id);
        return Result.success();
    }

    @DeleteMapping("/deleteBatch")
    public Result deleteBatch(@RequestBody List<Integer> ids){
        noticeService.deleteBatch(ids);
        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestBody Notice notice){
        noticeService.update(notice);
        return Result.success();
    }

    @GetMapping("/selectAll")
    public Result selectAll(Notice notice){
        return Result.success(noticeService.selectAll(notice));
    }
}
