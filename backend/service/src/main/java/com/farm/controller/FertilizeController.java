package com.farm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.farm.common.R;
import com.farm.entity.Fertilize;
import com.farm.mapper.FertilizeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/fertilize")
public class FertilizeController {
    @Autowired private FertilizeMapper mapper;

    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") long current,
                     @RequestParam(defaultValue = "10") long size,
                     @RequestParam(required = false) String keyword,
                     @RequestParam(required = false) Long planId,
                     @RequestParam(required = false) String type) {
        return R.ok(mapper.pageList(new Page<>(current, size), keyword, planId, type));
    }

    @PostMapping("/save")
    public R<?> save(@RequestBody Fertilize f) {
        if (f.getId() == null) mapper.insert(f); else mapper.updateById(f);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> del(@PathVariable Long id) { mapper.deleteById(id); return R.ok(); }
}
