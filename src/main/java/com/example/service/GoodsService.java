package com.example.service;

import com.example.entity.Goods;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.example.mapper.GoodsMapper;

import java.util.List;

@Service
public class GoodsService {

    @Autowired
    private GoodsMapper goodsMapper;

    public void add(Goods  goods) {
        goodsMapper.add(goods);
    }

    public List<Goods> selectAll(Goods  goods) {
        return goodsMapper.selectAll(goods);
    }

    public void delete(int id) {
        goodsMapper.deleteById(id);
    }

    public void deleteBatch(List<Integer> ids) {
        goodsMapper.deleteBatch(ids);
    }

    public void update(Goods  goods) {
        goodsMapper.update(goods);
    }

    public Goods selectById(Integer Id) {
        return goodsMapper.selectById(Id);
    }

    public PageInfo<Goods> selectPage(Goods  goods, int pageNum, int pageSize){
        PageHelper.startPage(pageNum, pageSize);
        List<Goods> postss = goodsMapper.selectAll(goods);
        return PageInfo.of(postss);
    }

}
