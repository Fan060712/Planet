package com.planetlive.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("pl_user_work")
public class UserWork {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("user_id")
    private Long userId;
    private String title;
    @TableField("content_html")
    private String contentHtml;
    @TableField("content_text")
    private String contentText;
    @TableField("image_url")
    private String imageUrl;
    @TableField("image_width")
    private Integer imageWidth;
    @TableField("image_height")
    private Integer imageHeight;
    @TableField("image_size")
    private Long imageSize;
    @TableField("image_mime")
    private String imageMime;
    @TableField("image_storage_path")
    private String imageStoragePath;
    @TableField("like_count")
    private Integer likeCount;
    @TableField("created_at")
    private LocalDateTime createdAt;
}
