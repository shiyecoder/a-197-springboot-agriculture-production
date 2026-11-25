package com.farm.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.farm.entity.Device;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

public interface DeviceMapper extends BaseMapper<Device> {

    @Select("<script>SELECT d.*, g.name greenhouse_name FROM t_device d " +
            "LEFT JOIN t_greenhouse g ON g.id=d.greenhouse_id " +
            "WHERE d.deleted=0 " +
            "<if test='kw!=null and kw!=\"\"'> AND (d.name LIKE CONCAT('%',#{kw},'%') OR d.code LIKE CONCAT('%',#{kw},'%'))</if>" +
            "<if test='ghId!=null'> AND d.greenhouse_id=#{ghId}</if>" +
            "<if test='type!=null and type!=\"\"'> AND d.type=#{type}</if>" +
            "<if test='status!=null'> AND d.status=#{status}</if>" +
            " ORDER BY d.id DESC</script>")
    IPage<Device> pageList(Page<Device> p, @Param("kw") String kw, @Param("ghId") Long ghId,
                           @Param("type") String type, @Param("status") Integer status);
}
