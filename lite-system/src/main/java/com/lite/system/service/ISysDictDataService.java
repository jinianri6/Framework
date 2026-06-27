package com.lite.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lite.system.domain.SysDictData;

import java.util.List;

/**
 * 字典数据 Service 接口
 */
public interface ISysDictDataService {

    /** 分页查询 */
    IPage<SysDictData> selectDictDataList(SysDictData dictData, Page<SysDictData> page);

    /** 根据字典类型查询所有数据 */
    List<SysDictData> selectDictDataByType(String dictType);

    /** 根据ID查 */
    SysDictData selectDictDataById(Long dictCode);

    /** 新增 */
    void insertDictData(SysDictData dictData);

    /** 修改 */
    void updateDictData(SysDictData dictData);

    /** 删除 */
    void deleteDictDataByIds(Long[] dictCodes);
}
