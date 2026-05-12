package com.planetlive.controller;

import com.planetlive.common.response.Result;
import com.planetlive.dto.AiDesignRequestDTO;
import com.planetlive.service.AiDesignService;
import com.planetlive.vo.AiDesignResultVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "AI 设计")
@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AiDesignController {

    private final AiDesignService aiDesignService;

    @Operation(summary = "生成概念稿")
    @PostMapping("/design")
    public Result<AiDesignResultVO> design(@Valid @RequestBody AiDesignRequestDTO dto) {
        return Result.success(aiDesignService.generate(dto));
    }

    @Operation(summary = "查询生图配额用量")
    @GetMapping("/quota")
    public Result<AiDesignResultVO> quota() {
        return Result.success(aiDesignService.quota());
    }
}
