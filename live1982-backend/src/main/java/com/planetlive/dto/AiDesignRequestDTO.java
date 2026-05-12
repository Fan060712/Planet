package com.planetlive.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AiDesignRequestDTO {
    @NotBlank(message = "请选择演唱会元素")
    private String element;
    @NotBlank(message = "请选择设计风格")
    private String style;
    private String palette;
    private String extraPrompt;
}
