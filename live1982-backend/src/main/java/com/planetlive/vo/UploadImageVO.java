package com.planetlive.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UploadImageVO {
    private String url;
    private Integer width;
    private Integer height;
    private Long size;
    private String mimeType;
    private String storagePath;
}
