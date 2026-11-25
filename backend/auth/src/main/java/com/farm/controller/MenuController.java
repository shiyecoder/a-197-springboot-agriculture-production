package com.farm.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.farm.common.R;
import com.farm.entity.SysMenu;
import com.farm.mapper.SysMenuMapper;
import com.farm.mapper.SysUserMapper;
import com.farm.config.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 菜单管理 / 当前用户菜单
 */
@RestController
@RequestMapping("/menu")
public class MenuController {

    @Autowired private SysMenuMapper menuMapper;
    @Autowired private SysUserMapper userMapper;

    /** 当前用户菜单（树形，自动过滤 hidden=1） */
    @GetMapping("/me")
    public R<?> me() {
        Long uid = UserContext.getUserId();
        List<SysMenu> all = menuMapper.selectByUserId(uid);
        // hidden=1 过滤（菜单管理隐藏）
        List<SysMenu> visible = all.stream().filter(m -> m.getHidden() == null || m.getHidden() == 0).collect(Collectors.toList());
        return R.ok(buildTree(visible, 0L));
    }

    /** 当前用户权限编码集合 */
    @GetMapping("/perms")
    public R<?> perms() {
        Long uid = UserContext.getUserId();
        Set<String> perms = menuMapper.selectByUserId(uid).stream()
                .map(SysMenu::getPerm).filter(p -> p != null && !p.isEmpty()).collect(Collectors.toSet());
        return R.ok(perms);
    }

    /** 全部菜单（树形） */
    @GetMapping("/list")
    public R<?> list() {
        List<SysMenu> all = menuMapper.selectList(new QueryWrapper<SysMenu>().orderByAsc("sort"));
        return R.ok(buildTree(all, 0L));
    }

    /** 全部菜单（树形，但隐藏 hidden=1，用于角色分配菜单） */
    @GetMapping("/assign-tree")
    public R<?> assignTree() {
        List<SysMenu> all = menuMapper.selectList(
                new QueryWrapper<SysMenu>().eq("hidden", 0).orderByAsc("sort"));
        return R.ok(buildTree(all, 0L));
    }

    @PostMapping("/save")
    public R<?> save(@RequestBody SysMenu m) {
        if (m.getId() == null) menuMapper.insert(m); else menuMapper.updateById(m);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> del(@PathVariable Long id) {
        menuMapper.deleteById(id);
        return R.ok();
    }

    private List<Map<String,Object>> buildTree(List<SysMenu> list, Long parentId) {
        List<Map<String,Object>> result = new ArrayList<>();
        for (SysMenu m : list) {
            if (Objects.equals(m.getParentId(), parentId)) {
                Map<String,Object> node = new LinkedHashMap<>();
                node.put("id", m.getId());
                node.put("parentId", m.getParentId());
                node.put("name", m.getName());
                node.put("path", m.getPath());
                node.put("component", m.getComponent());
                node.put("icon", m.getIcon());
                node.put("type", m.getType());
                node.put("perm", m.getPerm());
                node.put("sort", m.getSort());
                node.put("hidden", m.getHidden());
                List<Map<String,Object>> children = buildTree(list, m.getId());
                if (!children.isEmpty()) node.put("children", children);
                result.add(node);
            }
        }
        return result;
    }
}
