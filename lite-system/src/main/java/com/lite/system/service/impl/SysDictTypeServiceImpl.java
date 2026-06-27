package com.lite.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lite.common.exception.ServiceException;
import com.lite.system.domain.*;
import com.lite.system.mapper.SysDictDataMapper;
import com.lite.system.mapper.SysDictTypeMapper;
import com.lite.system.service.ISysDictTypeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
public class SysDictTypeServiceImpl implements ISysDictTypeService {

    private final SysDictTypeMapper dictTypeMapper;
    private final SysDictDataMapper dictDataMapper;

    public SysDictTypeServiceImpl(SysDictTypeMapper dictTypeMapper, SysDictDataMapper dictDataMapper) {
        this.dictTypeMapper = dictTypeMapper;
        this.dictDataMapper = dictDataMapper;
    }

    @Override
    public IPage<SysDictType> selectDictTypeList(SysDictType dictType, Page<SysDictType> page) {
        return dictTypeMapper.selectPage(page, new LambdaQueryWrapper<SysDictType>()
                .like(dictType.getDictName() != null, SysDictType::getDictName, dictType.getDictName())
                .like(dictType.getDictType() != null, SysDictType::getDictType, dictType.getDictType())
                .eq(dictType.getStatus() != null, SysDictType::getStatus, dictType.getStatus())
                .orderByAsc(SysDictType::getDictId));
    }

    @Override
    public List<SysDictType> selectDictTypeAll() {
        return dictTypeMapper.selectList(new LambdaQueryWrapper<SysDictType>()
                .eq(SysDictType::getStatus, "0"));
    }

    @Override
    public SysDictType selectDictTypeById(Long dictId) {
        return dictTypeMapper.selectById(dictId);
    }

    @Override
    public boolean checkDictTypeUnique(SysDictType dictType) {
        Long count = dictTypeMapper.selectCount(new LambdaQueryWrapper<SysDictType>()
                .eq(SysDictType::getDictType, dictType.getDictType())
                .ne(dictType.getDictId() != null, SysDictType::getDictId, dictType.getDictId()));
        return count == 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insertDictType(SysDictType dictType) {
        if (!checkDictTypeUnique(dictType)) {
            throw new ServiceException("字典类型已存在");
        }
        dictType.setCreateBy("admin");
        dictTypeMapper.insert(dictType);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDictType(SysDictType dictType) {
        if (!checkDictTypeUnique(dictType)) {
            throw new ServiceException("字典类型已存在");
        }
        dictType.setUpdateBy("admin");
        dictTypeMapper.updateById(dictType);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDictTypeByIds(Long[] dictIds) {
        for (Long dictId : dictIds) {
            SysDictType dictType = dictTypeMapper.selectById(dictId);
            if (dictType == null) continue;
            // 删除字典数据
            Long dataCount = dictDataMapper.selectCount(new LambdaQueryWrapper<SysDictData>()
                    .eq(SysDictData::getDictType, dictType.getDictType()));
            if (dataCount > 0) {
                dictDataMapper.delete(new LambdaQueryWrapper<SysDictData>()
                        .eq(SysDictData::getDictType, dictType.getDictType()));
            }
        }
        dictTypeMapper.deleteBatchIds(Arrays.asList(dictIds));
    }
}
