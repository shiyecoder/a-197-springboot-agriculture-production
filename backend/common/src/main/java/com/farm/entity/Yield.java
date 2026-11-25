package com.farm.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("t_yield")
public class Yield {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long planId;
    private LocalDate harvestDate;
    private BigDecimal weight;
    private String quality;
    private String recorder;
    private String remark;
    @TableLogic
    private Integer deleted;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String planName;
}
