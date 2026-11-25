package com.farm.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.farm.common.BizException;
import com.farm.common.R;
import com.farm.config.JwtUtil;
import com.farm.entity.SysUser;
import com.farm.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 认证：登录 / 注册
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired private SysUserMapper userMapper;
    @Autowired private PasswordEncoder encoder;
    @Autowired private JwtUtil jwtUtil;

    @PostMapping("/login")
    public R<?> login(@RequestBody Map<String,String> body) {
        String username = body.get("username");
        String password = body.get("password");
        if (username == null || password == null) throw new BizException("账号或密码不能为空");
        SysUser u = userMapper.selectOne(new QueryWrapper<SysUser>().eq("username", username));
        if (u == null) throw new BizException("账号不存在");
        if (u.getStatus() == 0) throw new BizException("账号已被禁用");
        if (!encoder.matches(password, u.getPassword())) throw new BizException("密码错误");
        String token = jwtUtil.generate(u.getId(), u.getUsername());
        Map<String,Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", safeUser(u));
        return R.ok(data);
    }

    @PostMapping("/register")
    public R<?> register(@RequestBody Map<String,String> body) {
        String username = body.get("username");
        String password = body.get("password");
        String nickname = body.getOrDefault("nickname", username);
        if (username == null || username.length() < 3) throw new BizException("账号长度至少3位");
        if (password == null || password.length() < 6) throw new BizException("密码长度至少6位");
        if (userMapper.selectCount(new QueryWrapper<SysUser>().eq("username", username)) > 0)
            throw new BizException("账号已存在");
        SysUser u = new SysUser();
        u.setUsername(username);
        u.setPassword(encoder.encode(password));
        u.setNickname(nickname);
        u.setStatus(1);
        userMapper.insert(u);
        // 默认分配 FARMER 角色（id=3）
        org.springframework.jdbc.core.JdbcTemplate jt = com.farm.config.SpringContextHolder.getBean(org.springframework.jdbc.core.JdbcTemplate.class);
        jt.update("INSERT INTO sys_user_role(user_id,role_id) VALUES(?,3)", u.getId());
        return R.ok("注册成功", null);
    }

    /** 当前登录用户信息 */
    @GetMapping("/me")
    public R<?> me() {
        Long uid = com.farm.config.UserContext.getUserId();
        SysUser u = userMapper.selectById(uid);
        if (u == null) throw new BizException(401, "未登录");
        List<String> roles = userMapper.selectRoleCodes(uid);
        Map<String,Object> data = new HashMap<>();
        data.put("user", safeUser(u));
        data.put("roles", roles);
        return R.ok(data);
    }

    private Map<String,Object> safeUser(SysUser u) {
        Map<String,Object> m = new HashMap<>();
        m.put("id", u.getId());
        m.put("username", u.getUsername());
        m.put("nickname", u.getNickname());
        m.put("avatar", u.getAvatar());
        m.put("phone", u.getPhone());
        m.put("email", u.getEmail());
        m.put("gender", u.getGender());
        m.put("intro", u.getIntro());
        m.put("status", u.getStatus());
        return m;
    }
}
