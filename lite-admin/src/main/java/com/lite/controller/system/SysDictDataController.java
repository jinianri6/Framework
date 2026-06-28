package com.lite.controller.system;

import com.lite.common.annotation.Log;
import com.lite.common.core.BaseController;
import com.lite.common.core.domain.R;
import com.lite.common.core.domain.TableDataInfo;
import com.lite.common.enums.BusinessType;
import com.lite.system.domain.SysDictData;
import com.lite.system.service.ISysDictDataService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 字典数据 Controller
 */
@RestController
@RequestMapping("/system/dict/data")
public class SysDictDataController extends BaseController {

    private final ISysDictDataService dictDataService;

    public SysDictDataController(ISysDictDataService dictDataService) {
        this.dictDataService = dictDataService;
    }

    /** 分页列表 */
    @GetMapping("/list")
    @PreAuthorize("@ss.hasPermi('system:dict:list')")
    public TableDataInfo<SysDictData> list(SysDictData dictData) {
        return getDataTable(dictDataService.selectDictDataList(dictData, startPage()));
    }

    /** 详情 */
    @GetMapping("/{dictCode}")
    @PreAuthorize("@ss.hasPermi('system:dict:query')")
    public R<SysDictData> getInfo(@PathVariable Long dictCode) {
        return R.ok(dictDataService.selectDictDataById(dictCode));
    }

    /** 根据字典类型查询数据列表（前端下拉框公共接口，只需登录） */
    @GetMapping("/type/{dictType}")
    public R<List<SysDictData>> dictType(@PathVariable String dictType) {
        return R.ok(dictDataService.selectDictDataByType(dictType));
    }

    /** 新增 */
    @PostMapping
    @Log(title = "字典数据", businessType = BusinessType.INSERT)
    @PreAuthorize("@ss.hasPermi('system:dict:add')")
    public R<Void> add(@Validated @RequestBody SysDictData dictData) {
        dictDataService.insertDictData(dictData);
        return R.ok();
    }

    /** 修改 */
    @PutMapping
    @Log(title = "字典数据", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('system:dict:edit')")
    public R<Void> edit(@Validated @RequestBody SysDictData dictData) {
        dictDataService.updateDictData(dictData);
        return R.ok();
    }

    /** 删除 */
    @DeleteMapping("/{dictCodes}")
    @Log(title = "字典数据", businessType = BusinessType.DELETE)
    @PreAuthorize("@ss.hasPermi('system:dict:remove')")
    public R<Void> remove(@PathVariable Long[] dictCodes) {
        dictDataService.deleteDictDataByIds(dictCodes);
        return R.ok();
    }
}
