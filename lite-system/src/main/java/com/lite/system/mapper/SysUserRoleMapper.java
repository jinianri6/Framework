package com.lite.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lite.system.domain.SysUserRole;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户角色关联 Mapper
 */
public interface SysUserRoleMapper extends BaseMapper<SysUserRole> {

    /**
     * 批量插入用户角色关联
     */
    int batchUserRole(@Param("list") List<SysUserRole> list);

    /**
     * 根据用户ID删除所有关联
     */
    int deleteByUserId(@Param("userId") Long userId);

    /**
     * 根据角色ID删除所有关联
     */
    int deleteByRoleId(@Param("roleId") Long roleId);
}
