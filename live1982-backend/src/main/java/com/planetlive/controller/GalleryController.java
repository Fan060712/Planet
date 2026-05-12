package com.planetlive.controller;

import com.planetlive.common.response.Result;
import com.planetlive.vo.GalleryItemVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "图库")
@RestController
@RequestMapping("/gallery")
public class GalleryController {

    @Operation(summary = "舞台与视觉素材（演示图）")
    @GetMapping("/list")
    public Result<List<GalleryItemVO>> list() {
        List<GalleryItemVO> items = List.of(
                new GalleryItemVO("未·LIVE 舞台灯光", "/images/gallery-1.jpg", "舞台"),
                new GalleryItemVO("开往1982 视觉主KV", "/images/gallery-2.jpg", "主题"),
                new GalleryItemVO("巡演现场氛围", "/images/gallery-3.jpg", "现场"),
                new GalleryItemVO("星空列车概念", "/images/gallery-4.jpg", "概念"),
                new GalleryItemVO("应援海", "/images/gallery-5.jpg", "粉丝"),
                new GalleryItemVO("乐队与编曲区", "/images/gallery-6.jpg", "幕后")
        );
        return Result.success(items);
    }
}
