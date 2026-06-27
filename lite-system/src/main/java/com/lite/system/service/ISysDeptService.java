package com.lite.system.service;

import com.lite.system.domain.SysDept;

import java.util.List;

/**
 * 部门 Service 接口
 */
public interface ISysDeptService {

    /** 查询部门列表 */
    List<SysDept> selectDeptList(SysDept dept);

    /** 构建部门树 */
    List<SysDept> buildDeptTree(List<SysDept> depts);

    /** 根据ID查部门 */
    SysDept selectDeptById(Long deptId);

    /** 新增部门 */
    void insertDept(SysDept dept);

    /** 修改部门 */
    void updateDept(SysDept dept);

    /** 删除部门 */
    void deleteDeptById(Long deptId);

    /** 校验部门名称唯一（同级下不可重复） */
    boolean checkDeptNameUnique(SysDept dept);
}
