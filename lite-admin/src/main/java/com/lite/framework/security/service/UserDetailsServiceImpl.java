package com.lite.framework.security.service;

import com.lite.common.enums.ResultCode;
import com.lite.common.exception.ServiceException;
import com.lite.framework.web.domain.LoginUser;
import com.lite.system.domain.SysUser;
import com.lite.system.mapper.SysMenuMapper;
import com.lite.system.mapper.SysUserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

/**
 * 用户详情加载服务 —— 从数据库加载用户、角色、权限
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private static final Logger log = LoggerFactory.getLogger(UserDetailsServiceImpl.class);

    private final SysUserMapper userMapper;
    private final SysMenuMapper menuMapper;

    public UserDetailsServiceImpl(SysUserMapper userMapper, SysMenuMapper menuMapper) {
        this.userMapper = userMapper;
        this.menuMapper = menuMapper;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser user = userMapper.selectUserByUserName(username);
        if (user == null) {
            log.warn("登录用户不存在：{}", username);
            throw new UsernameNotFoundException(ResultCode.LOGIN_FAIL.msg());
        }
        if ("1".equals(user.getStatus())) {
            log.warn("登录用户已停用：{}", username);
            throw new ServiceException(ResultCode.ACCOUNT_DISABLED.code(), ResultCode.ACCOUNT_DISABLED.msg());
        }
        if ("1".equals(user.getDelFlag())) {
            log.warn("登录用户已删除：{}", username);
            throw new UsernameNotFoundException(ResultCode.LOGIN_FAIL.msg());
        }

        Set<String> perms = new HashSet<>(menuMapper.selectMenuPermsByUserId(user.getUserId()));

        // 超级管理员（userId=1）拥有所有权限
        if (user.getUserId() == 1L) {
            perms.add("*:*:*");
        }

        LoginUser loginUser = new LoginUser();
        loginUser.setUser(user);
        loginUser.setPermissions(perms);
        return loginUser;
    }
}
