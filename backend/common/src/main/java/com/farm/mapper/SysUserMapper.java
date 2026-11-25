package com.farm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.farm.entity.SysUser;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

public interface SysUserMapper extends BaseMapper<SysUser> {

    /** 查询用户角色编码列表 */
    @Select("SELECT r.code FROM sys_user_role ur JOIN sys_role r ON r.id=ur.role_id WHERE ur.user_id=#{uid}")
    List<String> selectRoleCodes(@Param("uid") Long uid);

    /** 查询用户角色ID */
    @Select("SELECT role_id FROM sys_user_role WHERE user_id=#{uid}")
    List<Long> selectRoleIds(@Param("uid") Long uid);
}
