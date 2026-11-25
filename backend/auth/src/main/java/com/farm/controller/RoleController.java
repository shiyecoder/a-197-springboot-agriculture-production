package com.farm.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.farm.common.R;
import com.farm.entity.SysRole;
import com.farm.mapper.SysMenuMapper;
import com.farm.mapper.SysRoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 角色管理
 */
@RestController
@RequestMapping("/role")
public class RoleController {

    @Autowired private SysRoleMapper roleMapper;
    @Autowired private SysMenuMapper menuMapper;
    @Autowired private JdbcTemplate jt;

    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") long current,
                     @RequestParam(defaultValue = "10") long size,
                     @RequestParam(required = false) String keyword) {
        QueryWrapper<SysRole> w = new QueryWrapper<>();
        if (keyword != null && !keyword.isEmpty())
            w.and(q -> q.like("name", keyword).or().like("code", keyword));
        w.orderByDesc("id");
        return R.ok(roleMapper.selectPage(new Page<>(current, size), w));
    }

    @GetMapping("/list")
    public R<?> list() { return R.ok(roleMapper.selectList(null)); }

    @PostMapping("/save")
    public R<?> save(@RequestBody SysRole r) {
        if (r.getId() == null) roleMapper.insert(r); else roleMapper.updateById(r);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> del(@PathVariable Long id) {
        if (id <= 3) return R.fail("内置角色不可删除");
        roleMapper.deleteById(id);
        jt.update("DELETE FROM sys_role_menu WHERE role_id=?", id);
        jt.update("DELETE FROM sys_user_role WHERE role_id=?", id);
        return R.ok();
    }

    /** 获取角色已分配菜单ID列表 */
    @GetMapping("/{id}/menus")
    public R<?> menus(@PathVariable Long id) {
        return R.ok(menuMapper.selectMenuIdsByRole(id));
    }

    /** 分配菜单 */
    @PostMapping("/{id}/menus")
    public R<?> assign(@PathVariable Long id, @RequestBody Map<String, List<Long>> body) {
        List<Long> menuIds = body.get("menuIds");
        jt.update("DELETE FROM sys_role_menu WHERE role_id=?", id);
        if (menuIds != null) {
            for (Long mid : menuIds) {
                jt.update("INSERT INTO sys_role_menu(role_id,menu_id) VALUES(?,?)", id, mid);
            }
        }
        return R.ok();
    }
}
