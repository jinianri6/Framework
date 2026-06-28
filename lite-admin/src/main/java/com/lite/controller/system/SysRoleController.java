package com.lite.controller.system;

import com.lite.common.annotation.Log;
import com.lite.common.core.BaseController;
import com.lite.common.core.domain.R;
import com.lite.common.core.domain.TableDataInfo;
import com.lite.common.enums.BusinessType;
import com.lite.system.domain.SysRole;
import com.lite.system.service.ISysRoleService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色管理 Controller
 */
@RestController
@RequestMapping("/system/role")
public class SysRoleController extends BaseController {

    private final ISysRoleService roleService;

    public SysRoleController(ISysRoleService roleService) {
        this.roleService = roleService;
    }

    /**
     * 分页查询角色列表
     */
    @GetMapping("/list")
    @PreAuthorize("@ss.hasPermi('system:role:list')")
    public TableDataInfo<SysRole> list(SysRole role) {
        return getDataTable(roleService.selectRoleList(role, startPage()));
    }

    /**
     * 根据角色ID查详情
     */
    @GetMapping("/{roleId}")
    @PreAuthorize("@ss.hasPermi('system:role:query')")
    public R<SysRole> getInfo(@PathVariable Long roleId) {
        return R.ok(roleService.getById(roleId));
    }

    /**
     * 新增角色
     */
    @PostMapping
    @Log(title = "角色管理", businessType = BusinessType.INSERT)
    @PreAuthorize("@ss.hasPermi('system:role:add')")
    public R<Void> add(@Validated @RequestBody SysRole role) {
        roleService.insertRole(role);
        return R.ok();
    }

    /**
     * 修改角色
     */
    @PutMapping
    @Log(title = "角色管理", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('system:role:edit')")
    public R<Void> edit(@Validated @RequestBody SysRole role) {
        roleService.updateRole(role);
        return R.ok();
    }

    /**
     * 修改角色状态
     */
    @PutMapping("/changeStatus")
    @Log(title = "角色管理", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('system:role:edit')")
    public R<Void> changeStatus(@RequestBody SysRole role) {
        roleService.changeStatus(role);
        return R.ok();
    }

    /**
     * 删除角色
     */
    @DeleteMapping("/{roleIds}")
    @Log(title = "角色管理", businessType = BusinessType.DELETE)
    @PreAuthorize("@ss.hasPermi('system:role:remove')")
    public R<Void> remove(@PathVariable Long[] roleIds) {
        roleService.deleteRoleByIds(roleIds);
        return R.ok();
    }

    /**
     * 获取角色选择框列表（用于用户分配角色弹窗）
     */
    @GetMapping("/optionselect")
    public R<List<SysRole>> optionselect() {
        return R.ok(roleService.selectRoleAll());
    }

    /**
     * 查询角色已分配的菜单 ID 列表（用于分配权限弹窗回显）
     */
    @GetMapping("/authMenu/{roleId}")
    @PreAuthorize("@ss.hasPermi('system:role:edit')")
    public R<List<Long>> authMenu(@PathVariable Long roleId) {
        return R.ok(roleService.selectMenuIdsByRoleId(roleId));
    }

    /**
     * 分配角色菜单权限（仅更新菜单关联，不动角色本身）
     */
    @PutMapping("/authMenu")
    @Log(title = "角色管理", businessType = BusinessType.GRANT)
    @PreAuthorize("@ss.hasPermi('system:role:edit')")
    public R<Void> assignAuthMenu(@RequestBody SysRole role) {
        roleService.assignRoleMenu(role.getRoleId(), role.getMenuIds());
        return R.ok();
    }
}
