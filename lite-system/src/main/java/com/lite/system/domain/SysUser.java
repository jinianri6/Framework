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
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * 用户实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class SysUser extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long userId;

    private Long deptId;

    @NotBlank(message = "登录名不能为空")
    @Size(min = 2, max = 20, message = "登录名长度2-20个字符")
    private String userName;

    @Size(min = 0, max = 30, message = "昵称最多30个字符")
    private String nickName;

    private String email;

    private String phonenumber;

    private String sex;

    private String avatar;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 100, message = "密码长度6-100个字符")
    private String password;

    private String status;

    @TableLogic
    private String delFlag;

    // ==================== 非数据库字段 ====================

    /** 用户角色列表 */
    @TableField(exist = false)
    private List<SysRole> roles;

    /** 角色ID字符串（逗号分隔，用于前端表单） */
    @TableField(exist = false)
    private String roleIds;

    /** 岗位ID字符串 */
    @TableField(exist = false)
    private String postIds;
}
