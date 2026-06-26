package com.lite.system.domain.vo;

import lombok.Data;

import java.util.List;

/**
 * 用户角色分配 VO —— 已分配角色 + 可选角色
 */
@Data
public class AuthRoleVO {

    /** 用户已分配的角色ID列表 */
    private List<Long> checkedKeys;

    /** 所有可选角色列表 */
    private List<RoleOption> roles;

    @Data
    public static class RoleOption {
        private Long roleId;
        private String roleName;
        private String roleKey;
        private String status;
    }
}
