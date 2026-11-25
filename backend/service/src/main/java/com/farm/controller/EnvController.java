package com.farm.controller;

import com.farm.common.R;
import com.farm.entity.EnvData;
import com.farm.mapper.EnvDataMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 环境时序数据接口
 */
@RestController
@RequestMapping("/env")
public class EnvController {
    @Autowired private EnvDataMapper mapper;

    /** 实时：每个大棚最新一条 */
    @GetMapping("/realtime")
    public R<?> realtime() { return R.ok(mapper.latestPerGreenhouse()); }

    /** 历史趋势 */
    @GetMapping("/trend")
    public R<?> trend(@RequestParam Long greenhouseId,
                      @RequestParam(required = false) String start,
                      @RequestParam(required = false) String end) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime s = (start == null || start.isEmpty()) ? LocalDateTime.now().minusDays(7) : LocalDateTime.parse(start, fmt);
        LocalDateTime e = (end == null || end.isEmpty()) ? LocalDateTime.now() : LocalDateTime.parse(end, fmt);
        List<EnvData> list = mapper.selectTrend(greenhouseId, s, e);
        Map<String,Object> data = new HashMap<>();
        data.put("times", list.stream().map(d -> d.getTs().format(fmt)).toList());
        data.put("temperature", list.stream().map(EnvData::getTemperature).toList());
        data.put("humidity", list.stream().map(EnvData::getHumidity).toList());
        data.put("light", list.stream().map(EnvData::getLight).toList());
        data.put("co2", list.stream().map(EnvData::getCo2).toList());
        return R.ok(data);
    }
}
