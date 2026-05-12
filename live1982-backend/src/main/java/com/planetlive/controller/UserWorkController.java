package com.planetlive.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.planetlive.common.response.Result;
import com.planetlive.dto.UserWorkCreateDTO;
import com.planetlive.service.UserWorkService;
import com.planetlive.vo.UploadImageVO;
import com.planetlive.vo.UserWorkVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Tag(name = "我的作品")
@RestController
@RequestMapping("/works")
@RequiredArgsConstructor
public class UserWorkController {

    private final UserWorkService userWorkService;

    @Operation(summary = "作品列表")
    @GetMapping
    public Result<Page<UserWorkVO>> list(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(defaultValue = "desc") String sort) {
        return Result.success(userWorkService.listMine(current, size, sort));
    }

    @Operation(summary = "全部作品（社区发现页）")
    @GetMapping("/all")
    public Result<Page<UserWorkVO>> listAll(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "20") long size,
            @RequestParam(defaultValue = "desc") String sort) {
        return Result.success(userWorkService.listAll(current, size, sort));
    }

    @Operation(summary = "上传作品图片")
    @PostMapping("/upload")
    public Result<UploadImageVO> upload(@RequestPart("file") MultipartFile file) {
        return Result.success("上传成功", userWorkService.uploadImage(file));
    }

    @Operation(summary = "发布作品")
    @PostMapping
    public Result<UserWorkVO> save(
            @Valid @RequestPart("data") UserWorkCreateDTO dto,
            @RequestPart("file") MultipartFile file) {
        UploadImageVO img = userWorkService.uploadImage(file);
        return Result.success("发布成功", userWorkService.saveMine(dto, img));
    }

    @Operation(summary = "删除作品")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        userWorkService.removeMine(id);
        return Result.success("已删除", null);
    }

    @Operation(summary = "点赞作品")
    @PostMapping("/{id}/like")
    public Result<Map<String, Object>> like(@PathVariable Long id) {
        userWorkService.like(id);
        return Result.success("点赞成功", Map.of("liked", true));
    }

    @Operation(summary = "取消点赞")
    @PostMapping("/{id}/unlike")
    public Result<Map<String, Object>> unlike(@PathVariable Long id) {
        userWorkService.unlike(id);
        return Result.success("已取消点赞", Map.of("liked", false));
    }

    @Operation(summary = "查询点赞状态")
    @GetMapping("/{id}/like-status")
    public Result<Map<String, Object>> likeStatus(@PathVariable Long id) {
        boolean liked = userWorkService.likeStatus(id);
        return Result.success(Map.of("liked", liked));
    }

    @Operation(summary = "作品占位图（历史数据修复）")
    @GetMapping(value = "/placeholder/{id}.svg", produces = "image/svg+xml")
    public String placeholder(@PathVariable Long id) {
        String text = "作品#" + id;
        return "<svg xmlns='http://www.w3.org/2000/svg' width='1080' height='1080'>"
                + "<defs><linearGradient id='g' x1='0' x2='1' y1='0' y2='1'>"
                + "<stop offset='0%' stop-color='#1f2937'/><stop offset='100%' stop-color='#111827'/>"
                + "</linearGradient></defs>"
                + "<rect width='100%' height='100%' fill='url(#g)'/>"
                + "<text x='50%' y='48%' dominant-baseline='middle' text-anchor='middle' fill='#f3f4f6' font-size='62'>历史作品图片已修复</text>"
                + "<text x='50%' y='57%' dominant-baseline='middle' text-anchor='middle' fill='#9ca3af' font-size='42'>" + text + "</text>"
                + "</svg>";
    }
}
