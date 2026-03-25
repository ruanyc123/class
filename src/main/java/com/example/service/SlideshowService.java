package com.example.service;

import com.example.entity.Slideshow;
import com.example.mapper.SlideshowMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SlideshowService {

    @Autowired
    private SlideshowMapper slideshowMapper;

    public void add(Slideshow  slideshow) {
        slideshowMapper.add(slideshow);
    }

    public List<Slideshow> selectAll(Slideshow  slideshow) {
        return slideshowMapper.selectAll(slideshow);
    }

    public void delete(int id) {
        slideshowMapper.deleteById(id);
    }

    public void deleteBatch(List<Integer> ids) {
        slideshowMapper.deleteBatch(ids);
    }

    public void update(Slideshow  slideshow) {
        slideshowMapper.update(slideshow);
    }

    public Slideshow selectById(Integer Id) {
        return slideshowMapper.selectById(Id);
    }

    public PageInfo<Slideshow> selectPage(Slideshow  slideshow, int pageNum, int pageSize){
        PageHelper.startPage(pageNum, pageSize);
        List<Slideshow> postss = slideshowMapper.selectAll(slideshow);
        return PageInfo.of(postss);
    }

}
