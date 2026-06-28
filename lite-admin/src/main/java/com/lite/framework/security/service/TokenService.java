package com.lite.framework.security.service;

import cn.hutool.core.util.StrUtil;
import com.lite.framework.utils.JwtUtils;
import com.lite.framework.web.domain.LoginUser;
import com.lite.system.domain.SysUser;
import com.lite.system.mapper.SysMenuMapper;
import com.lite.system.mapper.SysUserMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Token 服务 —— 创建、解析、校验 JWT Token
 */
@Service
public class TokenService {

    private static final String HEADER = "Authorization";
    private static final String TOKEN_PREFIX = "Bearer ";

    private final JwtUtils jwtUtils;
    private final SysMenuMapper menuMapper;
    private final SysUserMapper userMapper;
    private final long expiration;

    public TokenService(JwtUtils jwtUtils,
                        SysMenuMapper menuMapper,
                        SysUserMapper userMapper,
                        @Value("${jwt.expiration}") long expiration) {
        this.jwtUtils = jwtUtils;
        this.menuMapper = menuMapper;
        this.userMapper = userMapper;
        this.expiration = expiration;
    }

    /** 创建 Token */
    public String createToken(LoginUser loginUser) {
        long now = System.currentTimeMillis();
        loginUser.setLoginTime(now);
        loginUser.setExpireTime(now + expiration * 60 * 1000);

        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", loginUser.getUser().getUserId());
        claims.put("userName", loginUser.getUsername());
        claims.put("loginTime", now);
        claims.put("expireTime", loginUser.getExpireTime());

        String token = jwtUtils.createToken(loginUser.getUser().getUserId().toString(), claims);
        loginUser.setToken(token);
        return token;
    }

    /** 从请求中解析 LoginUser（含权限重载） */
    public LoginUser getLoginUser(HttpServletRequest request) {
        String token = extractToken(request);
        if (StrUtil.isBlank(token)) {
            return null;
        }
        try {
            var claims = jwtUtils.parseToken(token);
            long expireTime = claims.get("expireTime", Long.class);
            if (System.currentTimeMillis() > expireTime) {
                return null;
            }

            Long userId = claims.get("userId", Long.class);

            // 从 DB 查询完整用户信息（含 deptName，JOIN sys_dept）
            SysUser user = userMapper.selectUserWithRolesById(userId);
            if (user == null) {
                return null;
            }

            // 从 DB 实时加载权限（权限变更立即生效）
            Set<String> perms = new HashSet<>(menuMapper.selectMenuPermsByUserId(userId));
            if (userId == 1L) {
                perms.add("*:*:*");
            }

            LoginUser loginUser = new LoginUser();
            loginUser.setUser(user);
            loginUser.setToken(token);
            loginUser.setLoginTime(claims.get("loginTime", Long.class));
            loginUser.setExpireTime(expireTime);
            loginUser.setPermissions(perms);
            return loginUser;
        } catch (Exception e) {
            return null;
        }
    }

    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader(HEADER);
        if (StrUtil.isNotBlank(header) && header.startsWith(TOKEN_PREFIX)) {
            return header.substring(TOKEN_PREFIX.length());
        }
        return null;
    }
}
