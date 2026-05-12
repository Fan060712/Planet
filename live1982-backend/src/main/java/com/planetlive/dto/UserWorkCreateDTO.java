package com.planetlive.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserWorkCreateDTO {
    @NotBlank(message = "标题不能为空")
    @Size(max = 100, message = "标题最多 100 字")
    private String title;
    @NotBlank(message = "内容不能为空")
    @Size(max = 8000, message = "内容过长")
    private String contentHtml;
    @Size(max = 2000, message = "内容过长")
    private String contentText;
}
