package com.lite.controller.system;

import com.lite.common.annotation.Log;
import com.lite.common.core.BaseController;
import com.lite.common.core.domain.R;
import com.lite.common.enums.BusinessType;
import com.lite.system.domain.SysMenu;
import com.lite.system.domain.vo.TreeSelectVO;
import com.lite.system.service.ISysMenuService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 菜单管理 Controller
 */
@RestController
@RequestMapping("/system/menu")
public class SysMenuController extends BaseController {

    private final ISysMenuService menuService;

    public SysMenuController(ISysMenuService menuService) {
        this.menuService = menuService;
    }

    /**
     * 菜单列表（扁平结构）
     */
    @GetMapping("/list")
    @PreAuthorize("@ss.hasPermi('system:menu:list')")
    public R<List<SysMenu>> list(SysMenu menu) {
        return R.ok(menuService.selectMenuList(menu));
    }

    /**
     * 根据菜单ID查详情
     */
    @GetMapping("/{menuId}")
    @PreAuthorize("@ss.hasPermi('system:menu:query')")
    public R<SysMenu> getInfo(@PathVariable Long menuId) {
        return R.ok(menuService.getById(menuId));
    }

    /**
     * 菜单下拉树（用于角色分配权限时的树形选择框）
     */
    @GetMapping("/treeselect")
    @PreAuthorize("@ss.hasPermi('system:menu:list')")
    public R<List<TreeSelectVO>> treeselect() {
        List<SysMenu> menus = menuService.selectMenuList(new SysMenu());
        return R.ok(menuService.buildMenuTreeSelect(menus));
    }

    /**
     * 新增菜单
     */
    @PostMapping
    @Log(title = "菜单管理", businessType = BusinessType.INSERT)
    @PreAuthorize("@ss.hasPermi('system:menu:add')")
    public R<Void> add(@Validated @RequestBody SysMenu menu) {
        menuService.insertMenu(menu);
        return R.ok();
    }

    /**
     * 修改菜单
     */
    @PutMapping
    @Log(title = "菜单管理", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('system:menu:edit')")
    public R<Void> edit(@Validated @RequestBody SysMenu menu) {
        menuService.updateMenu(menu);
        return R.ok();
    }

    /**
     * 删除菜单
     */
    @DeleteMapping("/{menuId}")
    @Log(title = "菜单管理", businessType = BusinessType.DELETE)
    @PreAuthorize("@ss.hasPermi('system:menu:remove')")
    public R<Void> remove(@PathVariable Long menuId) {
        menuService.deleteMenuById(menuId);
        return R.ok();
    }
}
