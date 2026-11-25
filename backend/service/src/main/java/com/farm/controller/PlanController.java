package com.farm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.farm.common.R;
import com.farm.entity.Plan;
import com.farm.mapper.PlanMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/plan")
public class PlanController {
    @Autowired private PlanMapper mapper;

    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") long current,
                     @RequestParam(defaultValue = "10") long size,
                     @RequestParam(required = false) String keyword,
                     @RequestParam(required = false) Long greenhouseId,
                     @RequestParam(required = false) Long cropId,
                     @RequestParam(required = false) Integer status) {
        return R.ok(mapper.pageList(new Page<>(current, size), keyword, greenhouseId, cropId, status));
    }

    @GetMapping("/list")
    public R<?> list() { return R.ok(mapper.selectList(null)); }

    @PostMapping("/save")
    public R<?> save(@RequestBody Plan p) {
        if (p.getId() == null) mapper.insert(p); else mapper.updateById(p);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> del(@PathVariable Long id) { mapper.deleteById(id); return R.ok(); }
}
