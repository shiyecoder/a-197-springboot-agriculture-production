package com.farm.controller;

import com.farm.common.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据大屏聚合接口（3 个大屏共用）。
 * 大屏 1：生产运营总览  /screen/production
 * 大屏 2：环境监控中心  /screen/environment
 * 大屏 3：报警与设备运行 /screen/alert
 */
@RestController
@RequestMapping("/screen")
public class ScreenController {

    @Autowired private JdbcTemplate jt;

    /** 生产运营大屏：作物结构 / 计划进度 / 产量趋势 / 施肥统计 / 大棚利用率 */
    @GetMapping("/production")
    public R<?> production() {
        Map<String, Object> d = new LinkedHashMap<>();
        d.put("totals", Map.of(
                "greenhouse", count("t_greenhouse"),
                "crop", count("t_crop"),
                "planRunning", scalar("SELECT COUNT(*) FROM t_plan WHERE deleted=0 AND status=2"),
                "yieldTotal", scalar("SELECT IFNULL(SUM(weight),0) FROM t_yield WHERE deleted=0"),
                "fertTotal", scalar("SELECT IFNULL(SUM(dosage),0) FROM t_fertilize WHERE deleted=0")
        ));
        // 作物分布（按计划数）
        d.put("cropPie", jt.queryForList(
                "SELECT c.name name, COUNT(p.id) value FROM t_crop c " +
                        "LEFT JOIN t_plan p ON p.crop_id=c.id AND p.deleted=0 " +
                        "WHERE c.deleted=0 GROUP BY c.id,c.name ORDER BY value DESC LIMIT 8"));
        // 近 30 天产量趋势（按天）
        d.put("yieldTrend", jt.queryForList(
                "SELECT DATE(harvest_date) day, SUM(weight) value FROM t_yield " +
                        "WHERE deleted=0 AND harvest_date >= DATE_SUB(CURDATE(), INTERVAL 30 DAY) " +
                        "GROUP BY DATE(harvest_date) ORDER BY day"));
        // 各大棚累计产量 Top
        d.put("yieldByGh", jt.queryForList(
                "SELECT g.name name, IFNULL(SUM(y.weight),0) value FROM t_greenhouse g " +
                        "LEFT JOIN t_plan p ON p.greenhouse_id=g.id AND p.deleted=0 " +
                        "LEFT JOIN t_yield y ON y.plan_id=p.id AND y.deleted=0 " +
                        "WHERE g.deleted=0 GROUP BY g.id,g.name ORDER BY value DESC LIMIT 8"));
        // 计划进度 Top10
        d.put("planTop", jt.queryForList(
                "SELECT p.name name, c.name crop, " +
                        " ROUND(LEAST(100, GREATEST(0, DATEDIFF(CURDATE(), p.start_date) * 100.0 / NULLIF(DATEDIFF(p.end_date, p.start_date),0))), 1) value " +
                        " FROM t_plan p LEFT JOIN t_crop c ON p.crop_id=c.id " +
                        " WHERE p.deleted=0 AND p.status=2 ORDER BY value DESC LIMIT 10"));
        // 施肥类型构成
        d.put("fertType", jt.queryForList(
                "SELECT fert_type name, SUM(dosage) value FROM t_fertilize WHERE deleted=0 GROUP BY fert_type"));
        // 最近 5 条产量
        d.put("recentYield", jt.queryForList(
                "SELECT y.id, y.harvest_date, y.weight qty, y.quality, c.name crop, g.name greenhouse " +
                        "FROM t_yield y LEFT JOIN t_plan p ON y.plan_id=p.id LEFT JOIN t_crop c ON p.crop_id=c.id " +
                        "LEFT JOIN t_greenhouse g ON p.greenhouse_id=g.id " +
                        "WHERE y.deleted=0 ORDER BY y.harvest_date DESC LIMIT 8"));
        return R.ok(d);
    }

    /** 环境监控大屏：5 项指标 + 各大棚最新值 + 近 24h 趋势 */
    @GetMapping("/environment")
    public R<?> environment() {
        Map<String, Object> d = new LinkedHashMap<>();
        d.put("totals", Map.of(
                "greenhouse", count("t_greenhouse"),
                "device", count("t_device"),
                "deviceOnline", scalar("SELECT COUNT(*) FROM t_device WHERE deleted=0 AND status=1"),
                "todayPoints", scalar("SELECT COUNT(*) FROM t_env_data WHERE DATE(ts)=CURDATE()")
        ));
        // 每个大棚最新一条
        d.put("realtime", jt.queryForList(
                "SELECT g.id greenhouseId, g.name greenhouseName, e.* FROM t_greenhouse g " +
                        "JOIN (SELECT t1.* FROM t_env_data t1 INNER JOIN " +
                        " (SELECT greenhouse_id, MAX(ts) ts FROM t_env_data GROUP BY greenhouse_id) t2 " +
                        " ON t1.greenhouse_id=t2.greenhouse_id AND t1.ts=t2.ts) e " +
                        " ON e.greenhouse_id=g.id WHERE g.deleted=0 ORDER BY g.id"));
        // 近 24h 各大棚平均温度
        d.put("tempTrend", jt.queryForList(
                "SELECT DATE_FORMAT(ts,'%H:00') hour, g.name name, ROUND(AVG(temperature),1) value " +
                        "FROM t_env_data e JOIN t_greenhouse g ON e.greenhouse_id=g.id " +
                        "WHERE ts >= DATE_SUB(NOW(), INTERVAL 24 HOUR) " +
                        "GROUP BY DATE_FORMAT(ts,'%H:00'), g.id, g.name ORDER BY hour"));
        // 全棚 5 指标当前平均
        d.put("avgMetrics", jt.queryForMap(
                "SELECT ROUND(AVG(temperature),1) temp, ROUND(AVG(humidity),1) humi, " +
                        " ROUND(AVG(light)) light, ROUND(AVG(co2)) co2, ROUND(AVG(soil),1) soil " +
                        " FROM t_env_data WHERE ts >= DATE_SUB(NOW(), INTERVAL 1 HOUR)"));
        // 5 项指标极值排行
        d.put("rank", Map.of(
                "tempHigh", jt.queryForList("SELECT g.name, ROUND(AVG(e.temperature),1) v FROM t_env_data e JOIN t_greenhouse g ON e.greenhouse_id=g.id WHERE e.ts>=DATE_SUB(NOW(),INTERVAL 1 HOUR) GROUP BY g.id,g.name ORDER BY v DESC LIMIT 5"),
                "humiLow", jt.queryForList("SELECT g.name, ROUND(AVG(e.humidity),1) v FROM t_env_data e JOIN t_greenhouse g ON e.greenhouse_id=g.id WHERE e.ts>=DATE_SUB(NOW(),INTERVAL 1 HOUR) GROUP BY g.id,g.name ORDER BY v ASC LIMIT 5")
        ));
        return R.ok(d);
    }

    /** 报警与设备大屏：报警实时流 + 等级/趋势/类型分布 + 设备状态 */
    @GetMapping("/alert")
    public R<?> alertScreen() {
        Map<String, Object> d = new LinkedHashMap<>();
        d.put("totals", Map.of(
                "alertTotal", count("t_alert"),
                "alertPending", scalar("SELECT COUNT(*) FROM t_alert WHERE deleted=0 AND status=0"),
                "alertCritical", scalar("SELECT COUNT(*) FROM t_alert WHERE deleted=0 AND level=1"),
                "device", count("t_device"),
                "deviceFault", scalar("SELECT COUNT(*) FROM t_device WHERE deleted=0 AND status=3")
        ));
        // 近 7 天报警趋势
        d.put("alertTrend", jt.queryForList(
                "SELECT DATE(occur_time) day, COUNT(*) value FROM t_alert " +
                        "WHERE deleted=0 AND occur_time >= DATE_SUB(CURDATE(), INTERVAL 7 DAY) " +
                        "GROUP BY DATE(occur_time) ORDER BY day"));
        // 报警等级分布
        d.put("levelPie", jt.queryForList(
                "SELECT CASE level WHEN 1 THEN '严重' WHEN 2 THEN '警告' ELSE '提示' END name, COUNT(*) value " +
                        " FROM t_alert WHERE deleted=0 GROUP BY level"));
        // 报警指标分布
        d.put("metricPie", jt.queryForList(
                "SELECT CASE metric WHEN 'temperature' THEN '温度' WHEN 'humidity' THEN '湿度' " +
                        " WHEN 'light' THEN '光照' WHEN 'co2' THEN 'CO2' WHEN 'soil' THEN '土壤' ELSE metric END name, " +
                        " COUNT(*) value FROM t_alert WHERE deleted=0 GROUP BY metric"));
        // 各大棚报警次数
        d.put("byGh", jt.queryForList(
                "SELECT g.name name, COUNT(a.id) value FROM t_greenhouse g " +
                        " LEFT JOIN t_alert a ON a.greenhouse_id=g.id AND a.deleted=0 " +
                        " WHERE g.deleted=0 GROUP BY g.id,g.name ORDER BY value DESC"));
        // 实时报警流（最近 10 条未处理）
        d.put("recent", jt.queryForList(
                "SELECT a.id, a.metric, a.value, a.threshold, a.level, a.occur_time ts, g.name greenhouseName " +
                        " FROM t_alert a LEFT JOIN t_greenhouse g ON a.greenhouse_id=g.id " +
                        " WHERE a.deleted=0 ORDER BY a.occur_time DESC LIMIT 10"));
        // 设备状态分布
        d.put("deviceStatus", jt.queryForList(
                "SELECT CASE status WHEN 1 THEN '在线' WHEN 2 THEN '离线' ELSE '故障' END name, COUNT(*) value " +
                        " FROM t_device WHERE deleted=0 GROUP BY status"));
        // 设备类型分布
        d.put("deviceType", jt.queryForList(
                "SELECT type name, COUNT(*) value FROM t_device WHERE deleted=0 GROUP BY type"));
        return R.ok(d);
    }

    private long count(String table) {
        Long n = jt.queryForObject("SELECT COUNT(*) FROM " + table + " WHERE deleted=0", Long.class);
        return n == null ? 0 : n;
    }
    private Number scalar(String sql) {
        Number n = jt.queryForObject(sql, Number.class);
        return n == null ? 0 : n;
    }
}
