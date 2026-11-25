package com.farm.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_crop")
public class Crop {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String variety;
    private Integer growDays;
    private BigDecimal tempMin;
    private BigDecimal tempMax;
    private BigDecimal humiMin;
    private BigDecimal humiMax;
    private Integer lightMin;
    private Integer lightMax;
    private String cover;
    private String keyPoints;
    @TableLogic
    private Integer deleted;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
