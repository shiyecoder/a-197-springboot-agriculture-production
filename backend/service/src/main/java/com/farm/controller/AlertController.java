package com.farm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.farm.common.BizException;
import com.farm.common.R;
import com.farm.config.UserContext;
import com.farm.entity.Alert;
import com.farm.mapper.AlertMapper;
import com.farm.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/alert")
public class AlertController {
    @Autowired private AlertMapper mapper;
    @Autowired private SysUserMapper userMapper;

    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") long current,
                     @RequestParam(defaultValue = "10") long size,
                     @RequestParam(required = false) Long greenhouseId,
                     @RequestParam(required = false) String metric,
                     @RequestParam(required = false) Integer level,
                     @RequestParam(required = false) Integer status) {
        return R.ok(mapper.pageList(new Page<>(current, size), greenhouseId, metric, level, status));
    }

    /** 处理报警 */
    @PostMapping("/{id}/handle")
    public R<?> handle(@PathVariable Long id, @RequestBody Map<String,String> body) {
        Alert a = mapper.selectById(id);
        if (a == null) throw new BizException("报警不存在");
        a.setStatus(1);
        a.setHandler(userMapper.selectById(UserContext.getUserId()).getNickname());
        a.setHandleTime(LocalDateTime.now());
        a.setRemark(body.get("remark"));
        mapper.updateById(a);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> del(@PathVariable Long id) { mapper.deleteById(id); return R.ok(); }
}
