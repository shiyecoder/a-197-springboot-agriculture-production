package com.farm.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.farm.common.R;
import com.farm.entity.Crop;
import com.farm.mapper.CropMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/crop")
public class CropController {
    @Autowired private CropMapper mapper;

    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") long current,
                     @RequestParam(defaultValue = "10") long size,
                     @RequestParam(required = false) String keyword) {
        QueryWrapper<Crop> w = new QueryWrapper<>();
        if (keyword != null && !keyword.isEmpty())
            w.and(q -> q.like("name", keyword).or().like("variety", keyword));
        w.orderByDesc("id");
        return R.ok(mapper.selectPage(new Page<>(current, size), w));
    }

    @GetMapping("/list")
    public R<?> list() { return R.ok(mapper.selectList(null)); }

    @PostMapping("/save")
    public R<?> save(@RequestBody Crop c) {
        if (c.getId() == null) mapper.insert(c); else mapper.updateById(c);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> del(@PathVariable Long id) { mapper.deleteById(id); return R.ok(); }
}
