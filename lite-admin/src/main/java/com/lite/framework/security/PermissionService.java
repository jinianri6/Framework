package com.lite.framework.security;

import com.lite.framework.security.SecurityUtils;
import com.lite.framework.web.domain.LoginUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * 权限校验服务 —— Bean 名称为 "ss"，供 @PreAuthorize 调用
 *
 * <pre>
 * 用法示例：
 * {@code @PreAuthorize("@ss.hasPermi('system:user:list')")}
 * {@code @PreAuthorize("@ss.hasRole('admin')")}
 * </pre>
 */
@Component("ss")
public class PermissionService {

    /** 所有权限（admin 用户跳过校验） */
    public static final String ALL_PERMISSIONS = "*:*:*";

    /** 超级管理员角色 */
    public static final String SUPER_ADMIN = "admin";

    /**
     * 是否有指定权限，支持多个权限逗号分隔
     */
    public boolean hasPermi(String permission) {
        if (permission == null || permission.isEmpty()) {
            return false;
        }
        LoginUser loginUser = getLoginUser();
        if (loginUser == null || loginUser.getPermissions() == null) {
            return false;
        }
        // 超级管理员拥有所有权限
        if (loginUser.getPermissions().contains(ALL_PERMISSIONS)) {
            return true;
        }
        for (String perm : permission.split(",")) {
            String trimmed = perm.trim();
            if (loginUser.getPermissions().contains(trimmed)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 是否有指定角色
     */
    public boolean hasRole(String role) {
        if (role == null || role.isEmpty()) {
            return false;
        }
        LoginUser loginUser = getLoginUser();
        if (loginUser == null) {
            return false;
        }
        // 从权限集合中推断角色（admin 角色拥有所有权限）
        Set<String> perms = loginUser.getPermissions();
        if (perms != null && perms.contains(ALL_PERMISSIONS)) {
            return true;
        }
        // 通过 SecurityContext 的 authorities 判断
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            return false;
        }
        for (String r : role.split(",")) {
            for (var authority : auth.getAuthorities()) {
                if (r.trim().equals(authority.getAuthority())) {
                    return true;
                }
            }
        }
        return false;
    }

    private LoginUser getLoginUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof LoginUser)) {
            return null;
        }
        return (LoginUser) auth.getPrincipal();
    }
}
