package com.lite.controller.system;

import com.lite.common.annotation.Log;
import com.lite.common.core.domain.R;
import com.lite.common.enums.BusinessType;
import com.lite.system.domain.SysDept;
import com.lite.system.service.ISysDeptService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 部门管理 Controller
 */
@RestController
@RequestMapping("/system/dept")
public class SysDeptController {

    private final ISysDeptService deptService;

    public SysDeptController(ISysDeptService deptService) {
        this.deptService = deptService;
    }

    /** 部门列表（扁平结构，前端构建树） */
    @GetMapping("/list")
    @PreAuthorize("@ss.hasPermi('system:dept:list')")
    public R<List<SysDept>> list(SysDept dept) {
        return R.ok(deptService.selectDeptList(dept));
    }

    /** 部门树 */
    @GetMapping("/tree")
    @PreAuthorize("@ss.hasPermi('system:dept:list')")
    public R<List<SysDept>> tree() {
        List<SysDept> depts = deptService.selectDeptList(new SysDept());
        return R.ok(deptService.buildDeptTree(depts));
    }

    /** 部门详情 */
    @GetMapping("/{deptId}")
    @PreAuthorize("@ss.hasPermi('system:dept:query')")
    public R<SysDept> getInfo(@PathVariable Long deptId) {
        return R.ok(deptService.selectDeptById(deptId));
    }

    /** 新增部门 */
    @PostMapping
    @Log(title = "部门管理", businessType = BusinessType.INSERT)
    @PreAuthorize("@ss.hasPermi('system:dept:add')")
    public R<Void> add(@Validated @RequestBody SysDept dept) {
        deptService.insertDept(dept);
        return R.ok();
    }

    /** 修改部门 */
    @PutMapping
    @Log(title = "部门管理", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('system:dept:edit')")
    public R<Void> edit(@Validated @RequestBody SysDept dept) {
        deptService.updateDept(dept);
        return R.ok();
    }

    /** 删除部门 */
    @DeleteMapping("/{deptId}")
    @Log(title = "部门管理", businessType = BusinessType.DELETE)
    @PreAuthorize("@ss.hasPermi('system:dept:remove')")
    public R<Void> remove(@PathVariable Long deptId) {
        deptService.deleteDeptById(deptId);
        return R.ok();
    }
}
