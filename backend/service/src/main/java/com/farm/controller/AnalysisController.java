package com.farm.controller;

import com.farm.common.R;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 数据分析：产量预测、环境-产量关联、分析报告
 */
@RestController
@RequestMapping("/analysis")
public class AnalysisController {

    @Autowired private JdbcTemplate jt;

    /** 产量预测：按计划历史采收，使用简单线性回归预测下一周期产量 */
    @GetMapping("/predict")
    public R<?> predict(@RequestParam Long planId) {
        List<Map<String,Object>> records = jt.queryForList(
                "SELECT harvest_date, weight FROM t_yield WHERE plan_id=? AND deleted=0 ORDER BY harvest_date", planId);
        if (records.size() < 2) {
            // 样本不足时使用 LinkedHashMap（Map.of 不允许 null 值，会抛 NPE）
            Map<String,Object> insufficient = new LinkedHashMap<>();
            insufficient.put("history", records);
            insufficient.put("predict", null);
            insufficient.put("formula", null);
            insufficient.put("message", "样本不足，需至少 2 条产量记录");
            return R.ok(insufficient);
        }
        // x = 第几次采收，y = 重量
        double n = records.size();
        double sumX = 0, sumY = 0, sumXY = 0, sumXX = 0;
        for (int i = 0; i < records.size(); i++) {
            double x = i + 1;
            double y = ((Number)records.get(i).get("weight")).doubleValue();
            sumX += x; sumY += y; sumXY += x*y; sumXX += x*x;
        }
        double k = (n*sumXY - sumX*sumY) / (n*sumXX - sumX*sumX);
        double b = (sumY - k*sumX) / n;
        double next = k * (n + 1) + b;
        Map<String,Object> result = new LinkedHashMap<>();
        result.put("history", records);
        result.put("k", round(k));
        result.put("b", round(b));
        result.put("predict", round(Math.max(0, next)));
        result.put("formula", String.format("y = %.2f x + %.2f", k, b));
        return R.ok(result);
    }

    /** 环境-产量关联：温度均值 vs 产量 散点 */
    @GetMapping("/relate")
    public R<?> relate() {
        // 按计划聚合
        List<Map<String,Object>> rows = jt.queryForList(
                "SELECT p.name name, " +
                "  (SELECT AVG(temperature) FROM t_env_data e WHERE e.greenhouse_id=p.greenhouse_id) tempAvg, " +
                "  (SELECT SUM(weight) FROM t_yield y WHERE y.plan_id=p.id AND y.deleted=0) total " +
                "FROM t_plan p WHERE p.deleted=0");
        // 过滤空
        rows.removeIf(r -> r.get("tempAvg") == null || r.get("total") == null);
        // 计算相关系数
        int n = rows.size();
        double r = 0;
        if (n > 1) {
            double sumX=0,sumY=0,sumXY=0,sumXX=0,sumYY=0;
            for (Map<String,Object> row : rows) {
                double x = ((Number)row.get("tempAvg")).doubleValue();
                double y = ((Number)row.get("total")).doubleValue();
                sumX += x; sumY += y; sumXY += x*y; sumXX += x*x; sumYY += y*y;
            }
            double num = n*sumXY - sumX*sumY;
            double den = Math.sqrt((n*sumXX - sumX*sumX) * (n*sumYY - sumY*sumY));
            r = den == 0 ? 0 : num/den;
        }
        Map<String,Object> data = new LinkedHashMap<>();
        data.put("points", rows);
        data.put("correlation", round(r));
        return R.ok(data);
    }

    /** 分析报告：按计划聚合产出 */
    @GetMapping("/report")
    public R<?> report(@RequestParam Long planId) {
        Map<String,Object> plan = jt.queryForMap(
                "SELECT p.*, g.name gh_name, c.name crop_name FROM t_plan p " +
                "LEFT JOIN t_greenhouse g ON g.id=p.greenhouse_id " +
                "LEFT JOIN t_crop c ON c.id=p.crop_id WHERE p.id=?", planId);
        Map<String,Object> envAvg = jt.queryForMap(
                "SELECT ROUND(AVG(temperature),2) tempAvg, ROUND(AVG(humidity),2) humiAvg, " +
                "ROUND(AVG(light),0) lightAvg, ROUND(AVG(co2),0) co2Avg " +
                "FROM t_env_data WHERE greenhouse_id=?", plan.get("greenhouse_id"));
        Map<String,Object> yieldSum = jt.queryForMap(
                "SELECT IFNULL(SUM(weight),0) total, COUNT(*) batch FROM t_yield WHERE plan_id=? AND deleted=0", planId);
        List<Map<String,Object>> ferts = jt.queryForList(
                "SELECT fert_name, fert_type, dosage, fert_time FROM t_fertilize WHERE plan_id=? AND deleted=0 ORDER BY fert_time", planId);
        Map<String,Object> data = new LinkedHashMap<>();
        data.put("plan", plan);
        data.put("envAvg", envAvg);
        data.put("yield", yieldSum);
        data.put("ferts", ferts);
        return R.ok(data);
    }

    private double round(double v) { return Math.round(v * 100) / 100.0; }

    /** 分析报告导出（HTML，浏览器可另存为 PDF） */
    @GetMapping("/report/export")
    public void exportReport(@RequestParam Long planId, HttpServletResponse resp) throws IOException {
        Map<String, Object> data = (Map<String, Object>) report(planId).getData();
        Map<String, Object> plan = (Map<String, Object>) data.get("plan");
        Map<String, Object> envAvg = (Map<String, Object>) data.get("envAvg");
        Map<String, Object> yieldSum = (Map<String, Object>) data.get("yield");
        List<Map<String, Object>> ferts = (List<Map<String, Object>>) data.get("ferts");

        String fileName = "分析报告_" + plan.get("name") + ".html";
        resp.setContentType("text/html;charset=UTF-8");
        resp.setHeader("Content-Disposition",
                "attachment; filename=\"" + URLEncoder.encode(fileName, StandardCharsets.UTF_8) + "\"");
        try (PrintWriter w = resp.getWriter()) {
            w.println("<!DOCTYPE html><html lang=\"zh-CN\"><head><meta charset=\"UTF-8\"><title>" + plan.get("name") + " 分析报告</title>");
            w.println("<style>body{font-family:'Microsoft YaHei',Arial;max-width:900px;margin:30px auto;color:#333;line-height:1.7}");
            w.println("h1{color:#1F6F4A;border-bottom:3px solid #1F6F4A;padding-bottom:8px}h2{color:#1F6F4A;margin-top:28px;border-left:4px solid #2C7BE5;padding-left:10px}");
            w.println("table{border-collapse:collapse;width:100%;margin-top:8px}th,td{border:1px solid #ddd;padding:8px 12px;text-align:left}th{background:#f3f8f5;color:#1F6F4A}");
            w.println(".kv{display:grid;grid-template-columns:160px 1fr 160px 1fr;gap:6px 12px}.kv b{color:#666;font-weight:normal}");
            w.println(".footer{margin-top:40px;color:#999;font-size:12px;text-align:center}</style></head><body>");
            w.println("<h1>" + plan.get("name") + " 种植分析报告</h1>");

            w.println("<h2>一、计划信息</h2><div class=\"kv\">");
            w.println("<b>编号</b><div>" + plan.get("code") + "</div><b>计划名称</b><div>" + plan.get("name") + "</div>");
            w.println("<b>大棚</b><div>" + plan.get("gh_name") + "</div><b>作物</b><div>" + plan.get("crop_name") + "</div>");
            w.println("<b>开始日期</b><div>" + plan.get("start_date") + "</div><b>结束日期</b><div>" + plan.get("end_date") + "</div>");
            w.println("<b>负责人</b><div>" + plan.get("leader") + "</div><b>预期产量(kg)</b><div>" + plan.get("expect_yield") + "</div></div>");

            w.println("<h2>二、环境平均</h2><div class=\"kv\">");
            w.println("<b>平均温度(℃)</b><div>" + envAvg.get("tempAvg") + "</div><b>平均湿度(%)</b><div>" + envAvg.get("humiAvg") + "</div>");
            w.println("<b>平均光照(lux)</b><div>" + envAvg.get("lightAvg") + "</div><b>平均CO2(ppm)</b><div>" + envAvg.get("co2Avg") + "</div></div>");

            w.println("<h2>三、产量统计</h2><div class=\"kv\">");
            w.println("<b>总产量(kg)</b><div>" + yieldSum.get("total") + "</div><b>采收次数</b><div>" + yieldSum.get("batch") + "</div></div>");

            w.println("<h2>四、施肥记录</h2><table><tr><th>肥料</th><th>类型</th><th>用量(kg)</th><th>时间</th></tr>");
            if (ferts == null || ferts.isEmpty()) {
                w.println("<tr><td colspan=\"4\" style=\"text-align:center;color:#999\">暂无施肥记录</td></tr>");
            } else {
                for (Map<String, Object> f : ferts) {
                    w.println("<tr><td>" + f.get("fert_name") + "</td><td>" + f.get("fert_type") +
                            "</td><td>" + f.get("dosage") + "</td><td>" + f.get("fert_time") + "</td></tr>");
                }
            }
            w.println("</table>");
            w.println("<div class=\"footer\">报告生成时间：" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) +
                    "　|　设施农业智慧生产大数据平台</div>");
            w.println("</body></html>");
        }
    }
}
