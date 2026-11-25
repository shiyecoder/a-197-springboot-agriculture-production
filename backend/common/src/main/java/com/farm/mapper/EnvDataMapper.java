package com.farm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.farm.entity.EnvData;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface EnvDataMapper extends BaseMapper<EnvData> {

    /** 各大棚最新一条 */
    @Select("SELECT e.*, g.name greenhouse_name FROM t_env_data e " +
            "JOIN (SELECT greenhouse_id, MAX(ts) mts FROM t_env_data GROUP BY greenhouse_id) m " +
            "ON m.greenhouse_id=e.greenhouse_id AND m.mts=e.ts " +
            "JOIN t_greenhouse g ON g.id=e.greenhouse_id WHERE g.deleted=0")
    List<EnvData> latestPerGreenhouse();

    /** 历史趋势 */
    @Select("SELECT * FROM t_env_data WHERE greenhouse_id=#{ghId} AND ts BETWEEN #{start} AND #{end} ORDER BY ts")
    List<EnvData> selectTrend(@Param("ghId") Long ghId, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    /** 近7日各大棚平均温度 */
    @Select("SELECT g.name name, DATE(e.ts) day, ROUND(AVG(e.temperature),2) value " +
            "FROM t_env_data e JOIN t_greenhouse g ON g.id=e.greenhouse_id " +
            "WHERE e.ts >= DATE_SUB(CURDATE(), INTERVAL 7 DAY) AND g.deleted=0 " +
            "GROUP BY g.id, day ORDER BY day")
    List<Map<String,Object>> avgTempLast7Days();
}
