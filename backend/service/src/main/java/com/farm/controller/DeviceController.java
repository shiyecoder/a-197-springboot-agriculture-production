package com.farm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.farm.common.R;
import com.farm.entity.Device;
import com.farm.mapper.DeviceMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/device")
public class DeviceController {
    @Autowired private DeviceMapper mapper;

    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") long current,
                     @RequestParam(defaultValue = "10") long size,
                     @RequestParam(required = false) String keyword,
                     @RequestParam(required = false) Long greenhouseId,
                     @RequestParam(required = false) String type,
                     @RequestParam(required = false) Integer status) {
        return R.ok(mapper.pageList(new Page<>(current, size), keyword, greenhouseId, type, status));
    }

    @PostMapping("/save")
    public R<?> save(@RequestBody Device d) {
        if (d.getId() == null) mapper.insert(d); else mapper.updateById(d);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> del(@PathVariable Long id) { mapper.deleteById(id); return R.ok(); }
}
