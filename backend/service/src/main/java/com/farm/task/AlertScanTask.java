package com.farm.task;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 环境异常扫描定时任务：
 * 1. 取每个大棚最近 1 小时新写入的环境数据；
 * 2. 找出该大棚关联的"进行中"种植计划对应作物的适宜区间作为阈值；
 * 3. 任一指标越界即向 t_alert 写入一条新报警（去重：同大棚+同指标+1小时内未处理报警不重复生成）。
 *
 * 启动后立即执行一次（initialDelay=10s），之后每 5 分钟执行一次。
 * 本任务使得需求文档 5.12 中"阈值规则可在作物管理中定义"成为闭环。
 */
@Component
public class AlertScanTask {

    private static final Logger log = LoggerFactory.getLogger(AlertScanTask.class);

    @Autowired
    private JdbcTemplate jt;

    /** 每 5 分钟扫描一次 */
    @Scheduled(initialDelay = 10_000, fixedDelay = 5 * 60_000)
    public void scan() {
        try {
            // 取每个大棚最近 1 小时的环境数据
            List<Map<String, Object>> envRows = jt.queryForList(
                    "SELECT e.greenhouse_id, e.ts, e.temperature, e.humidity, e.light, e.co2 " +
                    "FROM t_env_data e WHERE e.ts >= DATE_SUB(NOW(), INTERVAL 1 HOUR)");
            if (envRows.isEmpty()) {
                log.debug("[AlertScan] 最近1小时无环境数据，跳过");
                return;
            }

            // 取每个大棚"进行中"计划对应作物的适宜区间作为阈值；若无则使用兜底默认值
            Map<Long, Map<String, double[]>> ghThresholds = new HashMap<>();
            List<Map<String, Object>> th = jt.queryForList(
                    "SELECT p.greenhouse_id gh, c.temp_min, c.temp_max, c.humi_min, c.humi_max, c.light_min, c.light_max " +
                    "FROM t_plan p JOIN t_crop c ON c.id = p.crop_id " +
                    "WHERE p.status = 2 AND p.deleted = 0");
            for (Map<String, Object> r : th) {
                Long gh = ((Number) r.get("gh")).longValue();
                Map<String, double[]> m = new HashMap<>();
                m.put("temperature", new double[]{num(r.get("temp_min"), 10), num(r.get("temp_max"), 35)});
                m.put("humidity",    new double[]{num(r.get("humi_min"), 30), num(r.get("humi_max"), 90)});
                m.put("light",       new double[]{num(r.get("light_min"), 5000), num(r.get("light_max"), 60000)});
                m.put("co2",         new double[]{350, 1500});
                ghThresholds.put(gh, m);
            }
            // 默认阈值（无活跃计划的大棚）
            Map<String, double[]> def = new HashMap<>();
            def.put("temperature", new double[]{10, 35});
            def.put("humidity",    new double[]{30, 90});
            def.put("light",       new double[]{5000, 60000});
            def.put("co2",         new double[]{350, 1500});

            int created = 0;
            for (Map<String, Object> row : envRows) {
                Long gh = ((Number) row.get("greenhouse_id")).longValue();
                Map<String, double[]> rules = ghThresholds.getOrDefault(gh, def);
                created += check(gh, "temperature", num(row.get("temperature"), 0), rules.get("temperature"));
                created += check(gh, "humidity",    num(row.get("humidity"), 0),    rules.get("humidity"));
                created += check(gh, "light",       num(row.get("light"), 0),       rules.get("light"));
                created += check(gh, "co2",         num(row.get("co2"), 0),         rules.get("co2"));
            }
            if (created > 0) log.info("[AlertScan] 本次扫描生成 {} 条新报警", created);
        } catch (Exception e) {
            log.warn("[AlertScan] 扫描失败: {}", e.getMessage());
        }
    }

    private int check(Long greenhouseId, String metric, double value, double[] range) {
        if (range == null) return 0;
        boolean below = value < range[0];
        boolean above = value > range[1];
        if (!below && !above) return 0;

        // 1 小时去重：同大棚+同指标且未处理则跳过
        Integer dup = jt.queryForObject(
                "SELECT COUNT(*) FROM t_alert WHERE greenhouse_id=? AND metric=? AND status=0 " +
                "AND occur_time >= DATE_SUB(NOW(), INTERVAL 1 HOUR)",
                Integer.class, greenhouseId, metric);
        if (dup != null && dup > 0) return 0;

        // 级别：偏差 >20% 严重，>10% 警告，否则提示
        double mid = (range[0] + range[1]) / 2.0;
        double dev = Math.abs(value - (below ? range[0] : range[1])) / Math.max(mid, 1);
        int level = dev > 0.2 ? 1 : (dev > 0.1 ? 2 : 3);

        String thresholdStr = String.format("%s:%.2f~%.2f", below ? "<" : ">", range[0], range[1]);
        jt.update("INSERT INTO t_alert(greenhouse_id, metric, value, threshold, level, status, occur_time, remark) " +
                  "VALUES(?,?,?,?,?,0,?,?)",
                  greenhouseId, metric, value, thresholdStr, level, LocalDateTime.now(),
                  "系统自动生成：" + metric + " 超出适宜区间");
        return 1;
    }

    private double num(Object o, double def) {
        if (o == null) return def;
        return ((Number) o).doubleValue();
    }
}
