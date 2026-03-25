package com.example.controller;

import com.example.common.Result;
import com.example.entity.ActivityType;
import com.example.entity.Collect;
import com.example.service.ActivityTypeService;
import com.example.service.CollectService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/collect")
public class CollectController {
    @Autowired private CollectService collectService;

    @PostMapping("/add")
    public Result add(@RequestBody Collect collect){
        collectService.add(collect);
        return Result.success();
    }

    @GetMapping("/selectPage")
    public Result selectPage(Collect collect,
                             @RequestParam int pageNum,
                             @RequestParam int pageSize){
        return Result.success(collectService.selectPage(collect,pageNum, pageSize));
    }

    @GetMapping("/selectAll")
    public Result selectAll(Collect collect){
        log.info("收藏信息:{}", collect);
        return Result.success(collectService.selectAll(collect));
    }


    @DeleteMapping("/delete")
    public Result delete(@RequestBody Collect collect){
        collectService.delete(collect);
        return Result.success();
    }

    @DeleteMapping("/deleteBatch")
    public Result deleteBatch(@RequestBody List<Integer> ids){
        collectService.deleteBatch(ids);
        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestBody Collect collect){
        collectService.update(collect);
        return Result.success();
    }
}
