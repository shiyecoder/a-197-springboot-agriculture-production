package com.farm.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.farm.common.R;
import com.farm.config.UserContext;
import com.farm.entity.Notice;
import com.farm.mapper.NoticeMapper;
import com.farm.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notice")
public class NoticeController {
    @Autowired private NoticeMapper mapper;
    @Autowired private SysUserMapper userMapper;

    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") long current,
                     @RequestParam(defaultValue = "10") long size,
                     @RequestParam(required = false) String keyword) {
        QueryWrapper<Notice> w = new QueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) w.like("title", keyword);
        w.orderByDesc("top").orderByDesc("create_time");
        return R.ok(mapper.selectPage(new Page<>(current, size), w));
    }

    @GetMapping("/{id}")
    public R<?> get(@PathVariable Long id) { return R.ok(mapper.selectById(id)); }

    @PostMapping("/save")
    public R<?> save(@RequestBody Notice n) {
        if (n.getId() == null) {
            n.setPublisher(userMapper.selectById(UserContext.getUserId()).getNickname());
            mapper.insert(n);
        } else mapper.updateById(n);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> del(@PathVariable Long id) { mapper.deleteById(id); return R.ok(); }
}
