package com.farm.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.farm.common.R;
import com.farm.entity.Greenhouse;
import com.farm.mapper.GreenhouseMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/greenhouse")
public class GreenhouseController {
    @Autowired private GreenhouseMapper mapper;

    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") long current,
                     @RequestParam(defaultValue = "10") long size,
                     @RequestParam(required = false) String keyword,
                     @RequestParam(required = false) String type,
                     @RequestParam(required = false) Integer status) {
        QueryWrapper<Greenhouse> w = new QueryWrapper<>();
        if (keyword != null && !keyword.isEmpty())
            w.and(q -> q.like("name", keyword).or().like("code", keyword).or().like("location", keyword));
        if (type != null && !type.isEmpty()) w.eq("type", type);
        if (status != null) w.eq("status", status);
        w.orderByDesc("id");
        return R.ok(mapper.selectPage(new Page<>(current, size), w));
    }

    @GetMapping("/list")
    public R<?> list() { return R.ok(mapper.selectList(new QueryWrapper<Greenhouse>().orderByAsc("id"))); }

    @GetMapping("/{id}")
    public R<?> get(@PathVariable Long id) { return R.ok(mapper.selectById(id)); }

    @PostMapping("/save")
    public R<?> save(@RequestBody Greenhouse g) {
        if (g.getId() == null) mapper.insert(g); else mapper.updateById(g);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> del(@PathVariable Long id) { mapper.deleteById(id); return R.ok(); }
}
