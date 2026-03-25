package com.example.mapper;

import com.example.entity.Slideshow;

import java.util.List;

public interface SlideshowMapper {

    void add(Slideshow  slideshow);

    List<Slideshow> selectAll(Slideshow slideshow);

    void deleteById(int id);

    void deleteBatch(List<Integer> ids);

    void update(Slideshow slideshow);

    Slideshow selectById(Integer Id);
}
