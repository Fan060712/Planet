package com.planetlive.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.planetlive.dto.AiDesignRequestDTO;
import com.planetlive.service.AiDesignService;
import com.planetlive.vo.AiDesignResultVO;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiDesignServiceImpl implements AiDesignService {

    private final RestTemplate restTemplate;

    private static final String API_URL = "https://ark.cn-beijing.volces.com/api/v3/images/generations";
    private static final int DEFAULT_QUOTA = 200;
    private final AtomicInteger callCounter = new AtomicInteger(0);

    @Value("${app.ai.volcengine.api-key:}")
    private String apiKey;

    @Value("${app.ai.volcengine.model:doubao-seedream-5-0-260128}")
    private String model;

    @Value("${app.ai.volcengine.image-width:1728}")
    private int imageWidth;

    @Value("${app.ai.volcengine.image-height:2304}")
    private int imageHeight;

    @Override
    public AiDesignResultVO generate(AiDesignRequestDTO dto) {
        if (apiKey == null || apiKey.isBlank()) {
            return generatePlaceholder(dto);
        }

        String prompt = buildPrompt(dto);
        log.debug("豆包生图 prompt: {}", prompt);

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            String sizeParam = imageWidth + "x" + imageHeight;

            Map<String, Object> body = Map.of(
                    "model", model,
                    "prompt", prompt,
                    "size", sizeParam,
                    "response_format", "url",
                    "watermark", false
            );

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
            ResponseEntity<VolcengineResponse> response = restTemplate.postForEntity(
                    API_URL, request, VolcengineResponse.class);

            if (response.getBody() == null || response.getBody().getData() == null
                    || response.getBody().getData().isEmpty()) {
                log.warn("豆包生图返回为空，回退到占位图");
                return generatePlaceholder(dto);
            }

            String imageUrl = response.getBody().getData().get(0).getUrl();
            callCounter.incrementAndGet();
            String description = String.format(
                    "【开往1982 · AI 概念稿】\n元素：%s\n风格：%s\n配色：%s\n\n由豆包 Seedream 模型生成。",
                    dto.getElement(), dto.getStyle(),
                    dto.getPalette() == null ? "默认舞台紫蓝" : dto.getPalette());

            return new AiDesignResultVO(description, imageUrl, model, callCounter.get(), Math.max(0, DEFAULT_QUOTA - callCounter.get()));

        } catch (Exception e) {
            log.error("豆包生图调用失败: {}", e.getMessage());
            return generatePlaceholder(dto);
        }
    }

    public AiDesignResultVO quota() {
        int used = callCounter.get();
        return new AiDesignResultVO(
                "豆包 Seedream 生图用量统计",
                null,
                model,
                used,
                Math.max(0, DEFAULT_QUOTA - used)
        );
    }

    private String buildPrompt(AiDesignRequestDTO dto) {
        String element = dto.getElement();
        String style = dto.getStyle();
        String palette = dto.getPalette();
        String extra = dto.getExtraPrompt();

        String styleDesc = expandStyle(style);
        String paletteDesc = expandPalette(palette);

        return String.format("""
                Create a high-resolution, cinematic visual representation of a large-scale Chinese pop music concert featuring Zhang Jie.
                Core theme element: %s.
                Style direction: %s.
                Color palette: %s.
                
                Stage Design:
                - Implement a grand, stunning stage architecture with massive LED screens spanning the entire background
                - Display dynamic visual effects on screens including: flowing star rivers, cosmic nebulas, light particles, and dreamlike light trails
                - Incorporate extensive lighting elements: blue-purple lasers, white follow spots, and golden light beams emanating from all sides of the stage
                - Add realistic mist and smoke effects that interact naturally with the lighting to create volumetric light rays
                
                Performer:
                - Position a male singer in the center of the stage, shown from back or side-back perspective only (no visible facial features)
                - The singer should be captured in a passionate singing pose, holding a microphone
                - Costume: black or dark blue performance attire with precise spotlighting creating clear edge lighting that defines the silhouette
                
                Audience Scene:
                - Depict a massive crowd of tens of thousands of spectators waving blue light sticks, creating a spectacular starry sea effect
                - Implement layered depth: foreground blurred light sticks, midground cheering crowd, background stage and lighting array
                - Convey intense audience energy and engagement
                
                Composition:
                - Cinematic ultra-wide angle perspective from behind the audience or oblique side angle relative to the stage
                - Strong spatial layering and dramatic stage depth
                - Realistic volumetric lighting, natural smoke dispersion, light reflections from LED screens onto the stage floor
                - Exceptional image clarity, high resolution, premium visual quality
                
                Atmosphere:
                - Capture the climactic peak moment of the concert
                - Balance romance, excitement,震撼, and dreaminess
                - Cosmic, starry sky-inspired visual impact
                - Immersive live concert experience suitable for high-end music event promotion
                """,
                element, styleDesc, paletteDesc
        ) + (extra != null && !extra.isBlank() ? "\nAdditional requirements: " + extra : "");
    }

    private String expandStyle(String style) {
        if (style == null || style.isBlank()) return "modern concert visual style with blue-purple starry sky aesthetics";
        return switch (style) {
            case "中国风", "国风" -> "Chinese traditional style, ink wash painting meets modern neon, gold and red cultural elements";
            case "赛博朋克", "赛博", "霓虹" -> "cyberpunk style, neon lights, high contrast, futuristic digital质感";
            case "极简", "简约" -> "minimalist style, clean composition with negative space, modern graphic design";
            case "复古", "胶片" -> "vintage film style, warm tones, grain texture, soft scattered light, nostalgic atmosphere";
            case "科幻", "未来" -> "sci-fi futuristic style, interstellar space feel, grand cosmic spectacle";
            case "梦幻", "浪漫" -> "dreamy romantic style, soft halos, stardust, warm tones, ethereal beauty";
            case "手绘", "插画" -> "hand-drawn illustration style, watercolor texture, artistic flowing lines";
            case "暗黑", "哥特" -> "dark gothic style, deep shadows, dramatic contrast, mysterious stage atmosphere";
            default -> style + " style fused with concert stage visual aesthetics";
        };
    }

    private String expandPalette(String palette) {
        if (palette == null || palette.isBlank()) return "blue-purple starry sky tones, deep ocean blue, dreamy silver-white, golden highlights";
        return switch (palette) {
            case "紫蓝", "蓝紫" -> "blue-purple starry sky tones, deep cosmic blue, silver starlight accents";
            case "红金", "金红" -> "red and gold palette, warm celebratory tones, Chinese festive atmosphere";
            case "银白", "白" -> "silver-white cool tones, pure translucent, futuristic metallic sheen";
            case "粉紫", "粉色" -> "pink-purple romantic tones, soft gradients, warm dreamy atmosphere";
            case "黑金" -> "black and gold luxury palette, elegant high-end contrast, golden lines on dark background";
            case "蓝绿", "青" -> "blue-green fresh tones, ocean and starry sky fusion, refreshing visual experience";
            case "七彩", "彩虹" -> "multi-color rainbow palette, vibrant musical diversity, celebratory energy";
            default -> palette + " color scheme with stage lighting synergy";
        };
    }

    private AiDesignResultVO generatePlaceholder(AiDesignRequestDTO dto) {
        String seed = DigestUtil.md5Hex(dto.getElement() + dto.getStyle() + dto.getPalette() + System.nanoTime());
        String url = "https://picsum.photos/seed/" + seed.substring(0, 8) + "/800/1200";
        String desc = String.format(
                "【开往1982 · AI 概念稿】元素：%s；风格：%s；配色：%s。",
                dto.getElement(), dto.getStyle(),
                dto.getPalette() == null ? "默认舞台紫蓝" : dto.getPalette());
        if (dto.getExtraPrompt() != null && !dto.getExtraPrompt().isBlank()) {
            desc += "\n补充说明：" + dto.getExtraPrompt();
        }
        return new AiDesignResultVO(desc, url, null, callCounter.get(), Math.max(0, DEFAULT_QUOTA - callCounter.get()));
    }

    @Data
    static class VolcengineResponse {
        private Long created;
        private List<ImageData> data;

        @Data
        static class ImageData {
            private String url;
            private Long index;
        }
    }
}
