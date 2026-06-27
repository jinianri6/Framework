package com.lite.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lite.system.domain.SysDictData;
import com.lite.system.mapper.SysDictDataMapper;
import com.lite.system.service.ISysDictDataService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
public class SysDictDataServiceImpl implements ISysDictDataService {

    private final SysDictDataMapper dictDataMapper;

    public SysDictDataServiceImpl(SysDictDataMapper dictDataMapper) {
        this.dictDataMapper = dictDataMapper;
    }

    @Override
    public IPage<SysDictData> selectDictDataList(SysDictData dictData, Page<SysDictData> page) {
        return dictDataMapper.selectPage(page, new LambdaQueryWrapper<SysDictData>()
                .eq(dictData.getDictType() != null, SysDictData::getDictType, dictData.getDictType())
                .like(dictData.getDictLabel() != null, SysDictData::getDictLabel, dictData.getDictLabel())
                .eq(dictData.getStatus() != null, SysDictData::getStatus, dictData.getStatus())
                .orderByAsc(SysDictData::getDictType)
                .orderByAsc(SysDictData::getDictSort));
    }

    @Override
    public List<SysDictData> selectDictDataByType(String dictType) {
        return dictDataMapper.selectByDictType(dictType);
    }

    @Override
    public SysDictData selectDictDataById(Long dictCode) {
        return dictDataMapper.selectById(dictCode);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insertDictData(SysDictData dictData) {
        dictData.setCreateBy("admin");
        dictDataMapper.insert(dictData);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDictData(SysDictData dictData) {
        dictData.setUpdateBy("admin");
        dictDataMapper.updateById(dictData);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDictDataByIds(Long[] dictCodes) {
        dictDataMapper.deleteBatchIds(Arrays.asList(dictCodes));
    }
}
