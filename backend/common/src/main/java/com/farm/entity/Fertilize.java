package com.farm.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_fertilize")
public class Fertilize {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long planId;
    private String fertName;
    private String fertType;
    private BigDecimal dosage;
    private String method;
    private String operator;
    private LocalDateTime fertTime;
    private String effect;
    private String attach;
    @TableLogic
    private Integer deleted;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String planName;
}
