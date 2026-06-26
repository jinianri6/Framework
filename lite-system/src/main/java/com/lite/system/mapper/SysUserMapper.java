package com.lite.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lite.system.domain.SysUser;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户 Mapper
 */
public interface SysUserMapper extends BaseMapper<SysUser> {

    /** 根据用户名查询用户信息 */
    SysUser selectUserByUserName(@Param("userName") String userName);

    /** 根据用户ID查询用户及其角色信息（含部门名称） */
    SysUser selectUserWithRolesById(@Param("userId") Long userId);

    /** 分页查询用户列表（含部门名称，支持子部门过滤） */
    IPage<SysUser> selectUserList(Page<SysUser> page, @Param("user") SysUser user);
}
