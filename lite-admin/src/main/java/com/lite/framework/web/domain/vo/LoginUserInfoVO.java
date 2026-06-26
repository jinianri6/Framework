package com.lite.framework.web.domain.vo;

import lombok.Data;

import java.util.Set;

/**
 * 当前登录用户信息 VO
 */
@Data
public class LoginUserInfoVO {

    /** 用户基本信息 */
    private UserInfo user;

    /** 角色标识集合 */
    private Set<String> roles;

    /** 权限标识集合 */
    private Set<String> permissions;

    @Data
    public static class UserInfo {
        private Long userId;
        private String userName;
        private String nickName;
        private String avatar;
        private Long deptId;
    }
}
