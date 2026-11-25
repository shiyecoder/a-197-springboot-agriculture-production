package com.farm.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_greenhouse")
public class Greenhouse {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String code;
    private String name;
    private String location;
    private BigDecimal area;
    private String type;
    private String leader;
    private Integer status;
    private String cover;
    private String remark;
    @TableLogic
    private Integer deleted;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
