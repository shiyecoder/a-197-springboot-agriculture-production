package com.farm.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.farm.common.R;
import com.farm.entity.EnvData;
import com.farm.entity.Plan;
import com.farm.entity.Yield;
import com.farm.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 工作台首页统计接口（5-7 个图表）
 */
@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    @Autowired private GreenhouseMapper ghMapper;
    @Autowired private DeviceMapper deviceMapper;
    @Autowired private PlanMapper planMapper;
    @Autowired private AlertMapper alertMapper;
    @Autowired private YieldMapper yieldMapper;
    @Autowired private EnvDataMapper envMapper;
    @Autowired private JdbcTemplate jt;

    @GetMapping("/overview")
    public R<?> overview() {
        Map<String,Object> data = new LinkedHashMap<>();
        // 顶部统计
        data.put("greenhouseCount", ghMapper.selectCount(null));
        data.put("deviceCount", deviceMapper.selectCount(null));
        data.put("planRunning", planMapper.selectCount(new QueryWrapper<Plan>().eq("status", 2)));
        data.put("alertPending", alertMapper.countPending());

        // 1. 近7日各大棚平均温度
        data.put("tempTrend", envMapper.avgTempLast7Days());
        // 2. 近30日各作物产量
        data.put("yieldByCrop", yieldMapper.sumByCrop());
        // 3. 报警级别分布
        data.put("alertLevel", alertMapper.levelDistribution());
        // 4. 雷达图：选第一个大棚最近一次环境
        List<EnvData> realtime = envMapper.latestPerGreenhouse();
        if (!realtime.isEmpty()) {
            EnvData e = realtime.get(0);
            Map<String,Object> radar = new LinkedHashMap<>();
            radar.put("greenhouse", e.getGreenhouseName());
            radar.put("indicators", List.of(
                Map.of("name","温度","max",40),
                Map.of("name","湿度","max",100),
                Map.of("name","光照","max",60000),
                Map.of("name","CO2","max",2000),
                Map.of("name","土壤","max",100)
            ));
            radar.put("values", List.of(
                e.getTemperature(), e.getHumidity(), e.getLight(), e.getCo2(), e.getSoil()
            ));
            data.put("radar", radar);
        }
        // 5. 仪表盘：今日采集数据完整度（取实际已采集 / 期望条数 8大棚 * 24/6）
        Long todayCount = jt.queryForObject("SELECT COUNT(*) FROM t_env_data WHERE DATE(ts)=CURDATE()", Long.class);
        long expect = 8 * 4;
        data.put("dataIntegrity", expect == 0 ? 100 : Math.min(100, Math.round(todayCount * 100.0 / expect)));
        // 6. 进行中计划进度 Top5
        List<Map<String,Object>> top = jt.queryForList(
                "SELECT p.name name, " +
                " ROUND(LEAST(100, GREATEST(0, DATEDIFF(CURDATE(), p.start_date) * 100.0 / NULLIF(DATEDIFF(p.end_date, p.start_date),0))), 1) value " +
                " FROM t_plan p WHERE p.deleted=0 AND p.status=2 ORDER BY value DESC LIMIT 5");
        data.put("planTop", top);
        return R.ok(data);
    }
}
