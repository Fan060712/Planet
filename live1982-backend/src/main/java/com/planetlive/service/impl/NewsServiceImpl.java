package com.planetlive.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.planetlive.entity.News;
import com.planetlive.mapper.NewsMapper;
import com.planetlive.service.NewsService;
import org.springframework.stereotype.Service;

@Service
public class NewsServiceImpl extends ServiceImpl<NewsMapper, News> implements NewsService {
    @Override
    public Page<News> page(long current, long size) {
        return lambdaQuery().orderByDesc(News::getCreatedAt).page(new Page<>(current, size));
    }
}
