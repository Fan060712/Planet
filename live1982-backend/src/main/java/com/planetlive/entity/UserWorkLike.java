package com.planetlive.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("pl_user_work_like")
public class UserWorkLike {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("work_id")
    private Long workId;
    @TableField("user_id")
    private Long userId;
    @TableField("created_at")
    private LocalDateTime createdAt;
}
