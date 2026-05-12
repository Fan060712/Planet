package com.planetlive.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.planetlive.entity.ConcertResource;

public interface ConcertResourceService {
    Page<ConcertResource> page(String resType, long current, long size, String keyword);
}
