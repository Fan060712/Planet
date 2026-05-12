package com.planetlive.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.planetlive.entity.News;

public interface NewsService {
    Page<News> page(long current, long size);
}
