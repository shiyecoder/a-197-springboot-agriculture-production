package com.farm.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.farm.entity.Alert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

public interface AlertMapper extends BaseMapper<Alert> {

    @Select("<script>SELECT a.*, g.name greenhouse_name FROM t_alert a " +
            "LEFT JOIN t_greenhouse g ON g.id=a.greenhouse_id " +
            "WHERE a.deleted=0 " +
            "<if test='ghId!=null'> AND a.greenhouse_id=#{ghId}</if>" +
            "<if test='metric!=null and metric!=\"\"'> AND a.metric=#{metric}</if>" +
            "<if test='level!=null'> AND a.level=#{level}</if>" +
            "<if test='status!=null'> AND a.status=#{status}</if>" +
            " ORDER BY a.occur_time DESC</script>")
    IPage<Alert> pageList(Page<Alert> p, @Param("ghId") Long ghId, @Param("metric") String metric,
                          @Param("level") Integer level, @Param("status") Integer status);

    /** 报警级别分布 */
    @Select("SELECT level name, COUNT(*) value FROM t_alert WHERE deleted=0 GROUP BY level")
    List<Map<String,Object>> levelDistribution();

    /** 未处理数量 */
    @Select("SELECT COUNT(*) FROM t_alert WHERE deleted=0 AND status=0")
    long countPending();
}
