package com.farm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.farm.entity.SysMenu;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

public interface SysMenuMapper extends BaseMapper<SysMenu> {

    /** 查询用户拥有的菜单（去重） */
    @Select("SELECT DISTINCT m.* FROM sys_menu m " +
            "JOIN sys_role_menu rm ON rm.menu_id=m.id " +
            "JOIN sys_user_role ur ON ur.role_id=rm.role_id " +
            "WHERE ur.user_id=#{uid} ORDER BY m.sort")
    List<SysMenu> selectByUserId(@Param("uid") Long uid);

    /** 查询角色已分配菜单ID */
    @Select("SELECT menu_id FROM sys_role_menu WHERE role_id=#{rid}")
    List<Long> selectMenuIdsByRole(@Param("rid") Long rid);
}
