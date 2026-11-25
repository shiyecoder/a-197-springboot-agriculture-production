package com.farm.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_alert")
public class Alert {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long greenhouseId;
    private String metric;
    private BigDecimal value;
    private String threshold;
    private Integer level;
    private Integer status;
    private LocalDateTime occurTime;
    private String handler;
    private LocalDateTime handleTime;
    private String remark;
    @TableLogic
    private Integer deleted;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String greenhouseName;
}
