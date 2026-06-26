package com.lite.system.service;

import com.lite.system.domain.SysDept;

import java.util.List;

/**
 * 部门 Service 接口
 */
public interface ISysDeptService {

    /**
     * 查询部门列表
     */
    List<SysDept> selectDeptList(SysDept dept);

    /**
     * 构建部门树
     */
    List<SysDept> buildDeptTree(List<SysDept> depts);
}
