package com.planetlive.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserWorkVO {
    private Long id;
    private String title;
    private String contentHtml;
    private String contentText;
    private String imageUrl;
    private Integer imageWidth;
    private Integer imageHeight;
    private Long imageSize;
    private String imageMime;
    private Integer likeCount;
    private LocalDateTime createdAt;
    private String nickname;
    private String avatar;
    private Boolean liked;
}
