package com.farm.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("t_plan")
public class Plan {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String code;
    private Long greenhouseId;
    private Long cropId;
    private String name;
    private LocalDate startDate;
    private LocalDate endDate;
    private String leader;
    private Integer status;
    private BigDecimal expectYield;
    private String remark;
    @TableLogic
    private Integer deleted;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String greenhouseName;
    @TableField(exist = false)
    private String cropName;
}
