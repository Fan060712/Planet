package com.planetlive.controller;

import com.planetlive.common.response.Result;
import com.planetlive.entity.TourCity;
import com.planetlive.service.TourCityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "巡演地图")
@RestController
@RequestMapping("/tour")
@RequiredArgsConstructor
public class TourController {

    private final TourCityService tourCityService;

    @Operation(summary = "巡演城市坐标")
    @GetMapping("/cities")
    public Result<List<TourCity>> cities() {
        return Result.success(tourCityService.listAll());
    }
}
