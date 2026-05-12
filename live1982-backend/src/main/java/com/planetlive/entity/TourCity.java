package com.planetlive.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("pl_tour_city")
public class TourCity {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("city_name")
    private String cityName;
    private Double lng;
    private Double lat;
    private String venue;
    @TableField("show_time")
    private String showTime;
    private String highlight;
}
