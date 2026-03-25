package com.example.mapper;

import com.example.entity.Goods;

import java.util.List;

public interface GoodsMapper {

    void add(Goods  goods);

    List<Goods> selectAll(Goods goods);

    void deleteById(int id);

    void deleteBatch(List<Integer> ids);

    void update(Goods goods);

    Goods selectById(Integer Id);
}
