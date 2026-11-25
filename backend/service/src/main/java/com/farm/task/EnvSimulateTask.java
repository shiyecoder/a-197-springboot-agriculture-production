package com.farm.task;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 环境数据模拟器：每 10 秒为每个大棚生成一条贴近物理规律的环境数据。
 * - 温度/湿度/光照/CO2/土壤 在合理基线附近做随机游走（避免突变）；
 * - 光照根据当前小时呈正弦波（夜晚 0-50lux，正午峰值 4 万 lux）；
 * - 数据写入 t_env_data，供 /env/realtime、历史趋势、报警扫描共用。
 *
 * 通过 farm.simulate.enabled=false 关闭。
 */
@Component
public class EnvSimulateTask {

    private static final Logger log = LoggerFactory.getLogger(EnvSimulateTask.class);
    private final Random rnd = new Random();
    private final Map<Long, double[]> state = new ConcurrentHashMap<>();

    @Autowired private JdbcTemplate jt;
    @Value("${farm.simulate.enabled:true}") private boolean enabled;

    /** 每 10 秒生成一批 */
    @Scheduled(initialDelay = 5_000, fixedDelay = 10_000)
    public void tick() {
        if (!enabled) return;
        List<Map<String, Object>> houses = jt.queryForList(
                "SELECT id FROM t_greenhouse WHERE deleted=0");
        if (houses.isEmpty()) return;

        int hour = LocalDateTime.now().getHour();
        // 光照基线：6 点起升、12 点峰、18 点落
        double lightBase = Math.max(0, Math.sin((hour - 6) * Math.PI / 12.0)) * 40000;

        for (Map<String, Object> h : houses) {
            Long ghId = ((Number) h.get("id")).longValue();
            double[] s = state.computeIfAbsent(ghId, k -> new double[]{
                    22 + rnd.nextDouble() * 4,        // temp 22~26
                    65 + rnd.nextDouble() * 10,       // humi 65~75
                    lightBase + rnd.nextDouble() * 200,
                    600 + rnd.nextDouble() * 200,     // co2
                    55 + rnd.nextDouble() * 10        // soil
            });
            // 随机游走 + 钳制
            s[0] = clamp(s[0] + (rnd.nextDouble() - 0.5) * 0.6, 12, 38);
            s[1] = clamp(s[1] + (rnd.nextDouble() - 0.5) * 1.5, 30, 95);
            s[2] = clamp(lightBase + (rnd.nextDouble() - 0.5) * 1500, 0, 60000);
            s[3] = clamp(s[3] + (rnd.nextDouble() - 0.5) * 30, 350, 1800);
            s[4] = clamp(s[4] + (rnd.nextDouble() - 0.5) * 0.8, 20, 85);

            jt.update("INSERT INTO t_env_data(greenhouse_id, ts, temperature, humidity, light, co2, soil) " +
                            "VALUES (?, NOW(), ?, ?, ?, ?, ?)",
                    ghId, round1(s[0]), round1(s[1]), Math.round(s[2]), Math.round(s[3]), round1(s[4]));
        }
        log.debug("环境数据模拟器已为 {} 个大棚生成数据", houses.size());
    }

    private static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }
    private static double round1(double v) { return Math.round(v * 10) / 10.0; }
}
