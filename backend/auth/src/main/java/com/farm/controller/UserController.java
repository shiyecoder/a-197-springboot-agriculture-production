package com.farm.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.farm.common.BizException;
import com.farm.common.R;
import com.farm.config.UserContext;
import com.farm.entity.SysUser;
import com.farm.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户管理 + 个人信息
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired private SysUserMapper userMapper;
    @Autowired private PasswordEncoder encoder;
    @Autowired private JdbcTemplate jt;

    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") long current,
                     @RequestParam(defaultValue = "10") long size,
                     @RequestParam(required = false) String keyword,
                     @RequestParam(required = false) Integer status,
                     @RequestParam(required = false) Long roleId) {
        QueryWrapper<SysUser> w = new QueryWrapper<>();
        if (keyword != null && !keyword.isEmpty())
            w.and(q -> q.like("username", keyword).or().like("nickname", keyword).or().like("phone", keyword));
        if (status != null) w.eq("status", status);
        if (roleId != null) {
            List<Long> uids = jt.queryForList("SELECT user_id FROM sys_user_role WHERE role_id=?", Long.class, roleId);
            if (uids.isEmpty()) uids.add(-1L);
            w.in("id", uids);
        }
        w.orderByDesc("id");
        Page<SysUser> p = userMapper.selectPage(new Page<>(current, size), w);
        // 附加角色
        for (SysUser u : p.getRecords()) {
            u.setPassword(null);
            // role list
        }
        Map<String,Object> data = new HashMap<>();
        data.put("records", p.getRecords());
        data.put("total", p.getTotal());
        data.put("current", p.getCurrent());
        data.put("size", p.getSize());
        // 每个用户的角色
        Map<Long, List<Long>> roleMap = new HashMap<>();
        for (SysUser u : p.getRecords()) {
            roleMap.put(u.getId(), userMapper.selectRoleIds(u.getId()));
        }
        data.put("roleMap", roleMap);
        return R.ok(data);
    }

    @PostMapping("/save")
    public R<?> save(@RequestBody Map<String,Object> body) {
        Long id = body.get("id") == null ? null : Long.valueOf(body.get("id").toString());
        SysUser u;
        if (id == null) {
            u = new SysUser();
            u.setUsername((String)body.get("username"));
            String pwd = (String)body.getOrDefault("password", "123456");
            u.setPassword(encoder.encode(pwd));
        } else {
            u = userMapper.selectById(id);
            if (u == null) throw new BizException("用户不存在");
        }
        u.setNickname((String)body.get("nickname"));
        u.setPhone((String)body.get("phone"));
        u.setEmail((String)body.get("email"));
        if (body.get("gender") != null) u.setGender(Integer.valueOf(body.get("gender").toString()));
        u.setIntro((String)body.get("intro"));
        if (body.get("status") != null) u.setStatus(Integer.valueOf(body.get("status").toString()));
        if (id == null) userMapper.insert(u); else userMapper.updateById(u);

        // 角色
        if (body.get("roleIds") != null) {
            List<?> rids = (List<?>) body.get("roleIds");
            jt.update("DELETE FROM sys_user_role WHERE user_id=?", u.getId());
            for (Object rid : rids) {
                jt.update("INSERT INTO sys_user_role(user_id,role_id) VALUES(?,?)", u.getId(), Long.valueOf(rid.toString()));
            }
        }
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> del(@PathVariable Long id) {
        if (id == 1) return R.fail("超级管理员不可删除");
        userMapper.deleteById(id);
        jt.update("DELETE FROM sys_user_role WHERE user_id=?", id);
        return R.ok();
    }

    @PostMapping("/{id}/reset")
    public R<?> reset(@PathVariable Long id) {
        SysUser u = userMapper.selectById(id);
        if (u == null) throw new BizException("用户不存在");
        u.setPassword(encoder.encode("123456"));
        userMapper.updateById(u);
        return R.ok("密码已重置为 123456", null);
    }

    /** 个人中心-修改信息 */
    @PostMapping("/profile")
    public R<?> profile(@RequestBody Map<String,Object> body) {
        Long uid = UserContext.getUserId();
        SysUser u = userMapper.selectById(uid);
        if (u == null) throw new BizException(401, "未登录");
        u.setNickname((String)body.get("nickname"));
        u.setPhone((String)body.get("phone"));
        u.setEmail((String)body.get("email"));
        if (body.get("gender") != null) u.setGender(Integer.valueOf(body.get("gender").toString()));
        u.setIntro((String)body.get("intro"));
        if (body.get("avatar") != null) u.setAvatar((String) body.get("avatar"));
        userMapper.updateById(u);
        u.setPassword(null);
        return R.ok(u);
    }

    /** 修改密码 */
    @PostMapping("/password")
    public R<?> password(@RequestBody Map<String,String> body) {
        Long uid = UserContext.getUserId();
        SysUser u = userMapper.selectById(uid);
        if (u == null) throw new BizException(401, "未登录");
        String oldPwd = body.get("oldPassword");
        String newPwd = body.get("newPassword");
        if (newPwd == null || newPwd.length() < 6) throw new BizException("新密码至少6位");
        if (!encoder.matches(oldPwd, u.getPassword())) throw new BizException("旧密码错误");
        u.setPassword(encoder.encode(newPwd));
        userMapper.updateById(u);
        return R.ok();
    }

    /** 上传头像 */
    @PostMapping("/avatar")
    public R<?> avatar(@RequestBody Map<String,String> body) {
        Long uid = UserContext.getUserId();
        SysUser u = userMapper.selectById(uid);
        u.setAvatar(body.get("avatar"));
        userMapper.updateById(u);
        return R.ok(u.getAvatar());
    }
}
