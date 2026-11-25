package com.farm.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sys_menu")
public class SysMenu {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long parentId;
    private String name;
    private String path;
    private String component;
    private String icon;
    private String type;
    private String perm;
    private Integer sort;
    private Integer hidden;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
