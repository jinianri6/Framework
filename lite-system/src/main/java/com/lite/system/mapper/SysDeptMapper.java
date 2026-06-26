package com.lite.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lite.system.domain.SysDept;

import java.util.List;

/**
 * 部门 Mapper
 */
public interface SysDeptMapper extends BaseMapper<SysDept> {

    /**
     * 查询部门列表（支持子部门过滤）
     */
    List<SysDept> selectDeptList(SysDept dept);
}
