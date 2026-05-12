package com.planetlive.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("pl_concert_resource")
public class ConcertResource {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("res_type")
    private String resType;
    private String title;
    private String summary;
    @TableField("cover_url")
    private String coverUrl;
    private String detail;
}
