package com.planetlive.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.planetlive.entity.TourCity;
import com.planetlive.mapper.TourCityMapper;
import com.planetlive.service.TourCityService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TourCityServiceImpl extends ServiceImpl<TourCityMapper, TourCity> implements TourCityService {
    @Override
    public List<TourCity> listAll() {
        return lambdaQuery().orderByAsc(TourCity::getId).list();
    }
}
