package com.planetlive.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiDesignResultVO {
    private String description;
    private String imageUrl;
    private String model;
    private Integer totalCalls;
    private Integer remainingQuota;
}
