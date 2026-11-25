package com.farm.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("t_device")
public class Device {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String code;
    private Long greenhouseId;
    private String name;
    private String type;
    private String brand;
    private String image;
    private LocalDate installTime;
    private Integer status;
    private String remark;
    @TableLogic
    private Integer deleted;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String greenhouseName;
}
