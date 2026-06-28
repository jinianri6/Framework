package com.lite.controller.system;

import com.lite.common.annotation.Log;
import com.lite.common.core.BaseController;
import com.lite.common.core.domain.R;
import com.lite.common.core.domain.TableDataInfo;
import com.lite.common.enums.BusinessType;
import com.lite.system.domain.SysDictType;
import com.lite.system.service.ISysDictTypeService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 字典类型 Controller
 */
@RestController
@RequestMapping("/system/dict/type")
public class SysDictTypeController extends BaseController {

    private final ISysDictTypeService dictTypeService;

    public SysDictTypeController(ISysDictTypeService dictTypeService) {
        this.dictTypeService = dictTypeService;
    }

    /** 分页列表 */
    @GetMapping("/list")
    @PreAuthorize("@ss.hasPermi('system:dict:list')")
    public TableDataInfo<SysDictType> list(SysDictType dictType) {
        return getDataTable(dictTypeService.selectDictTypeList(dictType, startPage()));
    }

    /** 详情 */
    @GetMapping("/{dictId}")
    @PreAuthorize("@ss.hasPermi('system:dict:query')")
    public R<SysDictType> getInfo(@PathVariable Long dictId) {
        return R.ok(dictTypeService.selectDictTypeById(dictId));
    }

    /** 新增 */
    @PostMapping
    @Log(title = "字典管理", businessType = BusinessType.INSERT)
    @PreAuthorize("@ss.hasPermi('system:dict:add')")
    public R<Void> add(@Validated @RequestBody SysDictType dictType) {
        dictTypeService.insertDictType(dictType);
        return R.ok();
    }

    /** 修改 */
    @PutMapping
    @PreAuthorize("@ss.hasPermi('system:dict:edit')")
    public R<Void> edit(@Validated @RequestBody SysDictType dictType) {
        dictTypeService.updateDictType(dictType);
        return R.ok();
    }

    /** 删除 */
    @DeleteMapping("/{dictIds}")
    @Log(title = "字典管理", businessType = BusinessType.DELETE)
    @PreAuthorize("@ss.hasPermi('system:dict:remove')")
    public R<Void> remove(@PathVariable Long[] dictIds) {
        dictTypeService.deleteDictTypeByIds(dictIds);
        return R.ok();
    }

    /** 下拉选择列表（前端筛选用） */
    @GetMapping("/optionselect")
    public R<List<SysDictType>> optionselect() {
        return R.ok(dictTypeService.selectDictTypeAll());
    }
}
