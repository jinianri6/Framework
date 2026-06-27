package com.lite.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lite.system.domain.SysDictType;

import java.util.List;

/**
 * 字典类型 Service 接口
 */
public interface ISysDictTypeService {

    /** 分页查询 */
    IPage<SysDictType> selectDictTypeList(SysDictType dictType, Page<SysDictType> page);

    /** 查询所有（下拉选择用） */
    List<SysDictType> selectDictTypeAll();

    /** 根据ID查 */
    SysDictType selectDictTypeById(Long dictId);

    /** 新增 */
    void insertDictType(SysDictType dictType);

    /** 修改 */
    void updateDictType(SysDictType dictType);

    /** 删除 */
    void deleteDictTypeByIds(Long[] dictIds);

    /** 校验 dictType 唯一 */
    boolean checkDictTypeUnique(SysDictType dictType);
}
