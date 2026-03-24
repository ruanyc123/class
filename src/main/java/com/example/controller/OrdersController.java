package com.example.controller;

import com.example.common.Result;
import com.example.entity.Orders;
import com.example.service.OrdersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrdersController {
    @Autowired private OrdersService ordersService;

    @PostMapping("/add")
    public Result add(@RequestBody Orders orders){
        ordersService.add(orders);
        return Result.success();
    }

    @GetMapping("/selectPage")
    public Result selectPage(Orders orders,
                             @RequestParam int pageNum,
                             @RequestParam int pageSize){
        return Result.success(ordersService.selectPage(orders,pageNum, pageSize));
    }


    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable int id){
        return Result.success(ordersService.selectById(id));
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable int id){
        ordersService.delete(id);
        return Result.success();
    }

    @DeleteMapping("/deleteBatch")
    public Result deleteBatch(@RequestBody List<Integer> ids){
        ordersService.deleteBatch(ids);
        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestBody Orders orders){
        ordersService.update(orders);
        return Result.success();
    }

    @GetMapping("/selectAll")
    public Result selectAll(Orders orders){
        return Result.success(ordersService.selectAll(orders));
    }

    @GetMapping("/loadOrdersLength")
    public Result loadOrdersLength(Orders  orders){
        List< Orders> orderss = ordersService.selectAll(orders);
        return Result.success(orderss.size());
    }
}
