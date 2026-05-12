package com.planetlive.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.planetlive.entity.ConcertResource;
import com.planetlive.mapper.ConcertResourceMapper;
import com.planetlive.service.ConcertResourceService;
import org.springframework.stereotype.Service;

@Service
public class ConcertResourceServiceImpl extends ServiceImpl<ConcertResourceMapper, ConcertResource>
        implements ConcertResourceService {

    @Override
    public Page<ConcertResource> page(String resType, long current, long size, String keyword) {
        var q = lambdaQuery();
        if (StrUtil.isNotBlank(resType) && !"all".equalsIgnoreCase(resType)) {
            q.eq(ConcertResource::getResType, resType);
        }
        if (StrUtil.isNotBlank(keyword)) {
            q.and(w -> w.like(ConcertResource::getTitle, keyword).or().like(ConcertResource::getSummary, keyword));
        }
        return q.orderByDesc(ConcertResource::getId).page(new Page<>(current, size));
    }
}
