package com.farm.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.farm.entity.Fertilize;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface FertilizeMapper extends BaseMapper<Fertilize> {

    @Select("<script>SELECT f.*, p.name plan_name FROM t_fertilize f " +
            "LEFT JOIN t_plan p ON p.id=f.plan_id " +
            "WHERE f.deleted=0 " +
            "<if test='kw!=null and kw!=\"\"'> AND (f.fert_name LIKE CONCAT('%',#{kw},'%') OR f.operator LIKE CONCAT('%',#{kw},'%'))</if>" +
            "<if test='planId!=null'> AND f.plan_id=#{planId}</if>" +
            "<if test='type!=null and type!=\"\"'> AND f.fert_type=#{type}</if>" +
            " ORDER BY f.fert_time DESC</script>")
    IPage<Fertilize> pageList(Page<Fertilize> p, @Param("kw") String kw, @Param("planId") Long planId,
                              @Param("type") String type);
}
