package com.lite.controller.system;

import com.lite.common.core.domain.R;
import com.lite.system.domain.SysDept;
import com.lite.system.service.ISysDeptService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

    /**
     * 获取部门树（用于用户管理左侧部门树展示）
     */
    @GetMapping("/tree")
    @PreAuthorize("@ss.hasPermi('system:dept:list')")
    public R<List<SysDept>> tree() {
        List<SysDept> depts = deptService.selectDeptList(new SysDept());
        return R.ok(deptService.buildDeptTree(depts));
    }
}
