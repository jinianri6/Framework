package com.lite.controller.system;

import com.lite.common.annotation.Log;
import com.lite.common.core.BaseController;
import com.lite.common.core.domain.R;
import com.lite.common.core.domain.TableDataInfo;
import com.lite.common.enums.BusinessType;
import com.lite.system.domain.SysRole;
import com.lite.system.domain.SysUser;
import com.lite.system.domain.vo.AuthRoleVO;
import com.lite.system.service.ISysRoleService;
import com.lite.system.service.ISysUserService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户管理 Controller
 */
@RestController
@RequestMapping("/system/user")
public class SysUserController extends BaseController {

    private final ISysUserService userService;
    private final ISysRoleService roleService;

    public SysUserController(ISysUserService userService, ISysRoleService roleService) {
        this.userService = userService;
        this.roleService = roleService;
    }

    /**
     * 分页查询用户列表
     */
    @GetMapping("/list")
    @PreAuthorize("@ss.hasPermi('system:user:list')")
    public TableDataInfo<SysUser> list(SysUser user) {
        return getDataTable(userService.selectUserList(user, startPage()));
    }

    /**
     * 根据用户ID查详情
     */
    @GetMapping("/{userId}")
    @PreAuthorize("@ss.hasPermi('system:user:query')")
    public R<SysUser> getInfo(@PathVariable Long userId) {
        return R.ok(userService.selectUserById(userId));
    }

    /**
     * 新增用户
     */
    @PostMapping
    @Log(title = "用户管理", businessType = BusinessType.INSERT)
    @PreAuthorize("@ss.hasPermi('system:user:add')")
    public R<Void> add(@Validated @RequestBody SysUser user) {
        userService.insertUser(user);
        return R.ok();
    }

    /**
     * 修改用户
     */
    @PutMapping
    @Log(title = "用户管理", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('system:user:edit')")
    public R<Void> edit(@Validated @RequestBody SysUser user) {
        userService.updateUser(user);
        return R.ok();
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{userIds}")
    @Log(title = "用户管理", businessType = BusinessType.DELETE)
    @PreAuthorize("@ss.hasPermi('system:user:remove')")
    public R<Void> remove(@PathVariable Long[] userIds) {
        userService.deleteUserByIds(userIds);
        return R.ok();
    }

    /**
     * 重置密码
     */
    @PutMapping("/resetPwd")
    @Log(title = "用户管理", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('system:user:resetPwd')")
    public R<Void> resetPwd(@RequestBody SysUser user) {
        userService.resetPwd(user);
        return R.ok();
    }

    /**
     * 修改用户状态
     */
    @PutMapping("/changeStatus")
    @Log(title = "用户管理", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('system:user:edit')")
    public R<Void> changeStatus(@RequestBody SysUser user) {
        userService.changeStatus(user);
        return R.ok();
    }

    /**
     * 获取用户已分配的角色和所有可选角色（用于分配角色弹窗）
     */
    @GetMapping("/authRole/{userId}")
    @PreAuthorize("@ss.hasPermi('system:user:list')")
    public R<AuthRoleVO> authRole(@PathVariable Long userId) {
        AuthRoleVO vo = new AuthRoleVO();

        // 已分配的角色ID
        List<SysRole> userRoles = roleService.selectRolesByUserId(userId);
        List<Long> checkedKeys = userRoles.stream().map(SysRole::getRoleId).collect(Collectors.toList());
        vo.setCheckedKeys(checkedKeys);

        // 所有可选角色
        List<SysRole> allRoles = roleService.selectRoleAll();
        List<AuthRoleVO.RoleOption> options = allRoles.stream().map(r -> {
            AuthRoleVO.RoleOption opt = new AuthRoleVO.RoleOption();
            opt.setRoleId(r.getRoleId());
            opt.setRoleName(r.getRoleName());
            opt.setRoleKey(r.getRoleKey());
            opt.setStatus(r.getStatus());
            return opt;
        }).collect(Collectors.toList());
        vo.setRoles(options);

        return R.ok(vo);
    }
}
