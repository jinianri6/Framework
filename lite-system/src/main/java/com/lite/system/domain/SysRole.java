package com.lite.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.lite.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

/**
 * 角色实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("sys_role")
public class SysRole extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long roleId;

    @NotBlank(message = "角色名称不能为空")
    private String roleName;

    @NotBlank(message = "权限字符不能为空")
    private String roleKey;

    private Integer roleSort;

    private String dataScope;

    private String status;

    @TableLogic
    private String delFlag;

    // ==================== 非数据库字段 ====================

    /** 角色菜单列表 */
    @TableField(exist = false)
    private List<SysMenu> menus;

    /** 菜单ID字符串（逗号分隔，用于前端表单） */
    @TableField(exist = false)
    private String menuIds;
}
