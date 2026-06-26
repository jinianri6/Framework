package com.lite.framework.security.service;

import cn.hutool.core.util.StrUtil;
import com.lite.common.utils.JwtUtils;
import com.lite.framework.web.domain.LoginUser;
import com.lite.system.domain.SysUser;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * Token 服务 —— 创建、解析、校验 JWT Token
 */
@Service
public class TokenService {

    /** Token 请求头名称 */
    private static final String HEADER = "Authorization";
    /** Token 前缀 */
    private static final String TOKEN_PREFIX = "Bearer ";

    private final JwtUtils jwtUtils;

    private final long expiration;

    public TokenService(JwtUtils jwtUtils,
                        @Value("${jwt.expiration}") long expiration) {
        this.jwtUtils = jwtUtils;
        this.expiration = expiration;
    }

    /**
     * 创建 Token
     */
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

    /**
     * 从请求中解析 LoginUser
     */
    public LoginUser getLoginUser(HttpServletRequest request) {
        String token = extractToken(request);
        if (StrUtil.isBlank(token)) {
            return null;
        }
        try {
            var claims = jwtUtils.parseToken(token);
            // 校验是否过期
            long expireTime = claims.get("expireTime", Long.class);
            if (System.currentTimeMillis() > expireTime) {
                return null;
            }

            SysUser user = new SysUser();
            user.setUserId(claims.get("userId", Long.class));
            user.setUserName(claims.get("userName", String.class));

            LoginUser loginUser = new LoginUser();
            loginUser.setUser(user);
            loginUser.setToken(token);
            loginUser.setLoginTime(claims.get("loginTime", Long.class));
            loginUser.setExpireTime(expireTime);
            return loginUser;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 从 Header 中提取 Token
     */
    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader(HEADER);
        if (StrUtil.isNotBlank(header) && header.startsWith(TOKEN_PREFIX)) {
            return header.substring(TOKEN_PREFIX.length());
        }
        return null;
    }
}
