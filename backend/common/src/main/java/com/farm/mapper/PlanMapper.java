package com.farm.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.farm.entity.Plan;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface PlanMapper extends BaseMapper<Plan> {

    @Select("<script>SELECT p.*, g.name greenhouse_name, c.name crop_name FROM t_plan p " +
            "LEFT JOIN t_greenhouse g ON g.id=p.greenhouse_id " +
            "LEFT JOIN t_crop c ON c.id=p.crop_id " +
            "WHERE p.deleted=0 " +
            "<if test='kw!=null and kw!=\"\"'> AND (p.name LIKE CONCAT('%',#{kw},'%') OR p.code LIKE CONCAT('%',#{kw},'%'))</if>" +
            "<if test='ghId!=null'> AND p.greenhouse_id=#{ghId}</if>" +
            "<if test='cropId!=null'> AND p.crop_id=#{cropId}</if>" +
            "<if test='status!=null'> AND p.status=#{status}</if>" +
            " ORDER BY p.id DESC</script>")
    IPage<Plan> pageList(Page<Plan> p, @Param("kw") String kw, @Param("ghId") Long ghId,
                         @Param("cropId") Long cropId, @Param("status") Integer status);
}
