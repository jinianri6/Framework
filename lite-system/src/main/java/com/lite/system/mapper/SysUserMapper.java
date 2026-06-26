package com.lite.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lite.system.domain.SysUser;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户 Mapper
 */
public interface SysUserMapper extends BaseMapper<SysUser> {

    /**
     * 根据用户ID查询用户及其角色信息（后续阶段补充 XML 实现）
     */
    SysUser selectUserWithRolesById(@Param("userId") Long userId);

    /**
     * 根据用户名查询用户及其角色信息（后续阶段补充 XML 实现）
     */
    SysUser selectUserWithRolesByUserName(@Param("userName") String userName);

    /**
     * 根据条件分页查询用户列表（含部门名称，后续阶段补充 XML）
     */
    List<SysUser> selectUserList(SysUser user);
}
