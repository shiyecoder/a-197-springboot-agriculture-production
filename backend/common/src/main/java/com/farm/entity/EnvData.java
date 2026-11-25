package com.farm.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_env_data")
public class EnvData {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long greenhouseId;
    private LocalDateTime ts;
    private BigDecimal temperature;
    private BigDecimal humidity;
    private Integer light;
    private Integer co2;
    private BigDecimal soil;

    @TableField(exist = false)
    private String greenhouseName;
}
