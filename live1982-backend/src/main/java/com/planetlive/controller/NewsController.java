package com.planetlive.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.planetlive.common.response.Result;
import com.planetlive.entity.News;
import com.planetlive.service.NewsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "演出资讯")
@RestController
@RequestMapping("/news")
@RequiredArgsConstructor
public class NewsController {

    private final NewsService newsService;

    @Operation(summary = "分页资讯")
    @GetMapping("/page")
    public Result<Page<News>> page(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size) {
        return Result.success(newsService.page(current, size));
    }
}
