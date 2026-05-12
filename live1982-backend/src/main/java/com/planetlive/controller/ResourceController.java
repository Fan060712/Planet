package com.planetlive.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.planetlive.common.response.Result;
import com.planetlive.entity.ConcertResource;
import com.planetlive.service.ConcertResourceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "演唱会资源")
@RestController
@RequestMapping("/resources")
@RequiredArgsConstructor
public class ResourceController {

    private final ConcertResourceService concertResourceService;

    @Operation(summary = "分页资源", description = "resType: tour / song / stage / theme / all")
    @GetMapping("/page")
    public Result<Page<ConcertResource>> page(
            @RequestParam(defaultValue = "all") String resType,
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "12") long size,
            @RequestParam(required = false) String keyword) {
        return Result.success(concertResourceService.page(resType, current, size, keyword));
    }
}
