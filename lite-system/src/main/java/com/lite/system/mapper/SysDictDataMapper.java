package com.lite.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lite.system.domain.SysDictData;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 字典数据 Mapper
 */
public interface SysDictDataMapper extends BaseMapper<SysDictData> {

    /**
     * 根据字典类型查询字典数据
     */
    List<SysDictData> selectByDictType(@Param("dictType") String dictType);
}
