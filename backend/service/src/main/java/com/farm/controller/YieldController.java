package com.farm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.farm.common.R;
import com.farm.entity.Yield;
import com.farm.mapper.YieldMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/yield")
public class YieldController {
    @Autowired private YieldMapper mapper;

    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") long current,
                     @RequestParam(defaultValue = "10") long size,
                     @RequestParam(required = false) String keyword,
                     @RequestParam(required = false) Long planId,
                     @RequestParam(required = false) String quality) {
        return R.ok(mapper.pageList(new Page<>(current, size), keyword, planId, quality));
    }

    @PostMapping("/save")
    public R<?> save(@RequestBody Yield y) {
        if (y.getId() == null) mapper.insert(y); else mapper.updateById(y);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> del(@PathVariable Long id) { mapper.deleteById(id); return R.ok(); }
}
