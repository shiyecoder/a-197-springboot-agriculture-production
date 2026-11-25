package com.farm.common;

import lombok.Data;

/**
 * 通用分页查询参数
 */
@Data
public class PageQuery {
    /** 当前页 */
    private Long current = 1L;
    /** 每页条数 */
    private Long size = 10L;
    /** 关键字 */
    private String keyword;
}
