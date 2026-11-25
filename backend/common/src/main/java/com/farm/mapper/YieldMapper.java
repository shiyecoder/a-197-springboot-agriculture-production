package com.farm.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.farm.entity.Yield;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

public interface YieldMapper extends BaseMapper<Yield> {

    @Select("<script>SELECT y.*, p.name plan_name FROM t_yield y " +
            "LEFT JOIN t_plan p ON p.id=y.plan_id " +
            "WHERE y.deleted=0 " +
            "<if test='kw!=null and kw!=\"\"'> AND (y.recorder LIKE CONCAT('%',#{kw},'%') OR p.name LIKE CONCAT('%',#{kw},'%'))</if>" +
            "<if test='planId!=null'> AND y.plan_id=#{planId}</if>" +
            "<if test='quality!=null and quality!=\"\"'> AND y.quality=#{quality}</if>" +
            " ORDER BY y.harvest_date DESC</script>")
    IPage<Yield> pageList(Page<Yield> p, @Param("kw") String kw, @Param("planId") Long planId,
                          @Param("quality") String quality);

    /** 近30日各作物产量汇总 */
    @Select("SELECT c.name name, IFNULL(SUM(y.weight),0) value FROM t_crop c " +
            "LEFT JOIN t_plan p ON p.crop_id=c.id AND p.deleted=0 " +
            "LEFT JOIN t_yield y ON y.plan_id=p.id AND y.deleted=0 AND y.harvest_date >= DATE_SUB(CURDATE(), INTERVAL 30 DAY) " +
            "WHERE c.deleted=0 GROUP BY c.id ORDER BY value DESC")
    List<Map<String,Object>> sumByCrop();
}
