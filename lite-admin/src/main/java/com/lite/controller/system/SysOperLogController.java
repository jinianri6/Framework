package com.lite.controller.system;

import com.lite.common.core.BaseController;
import com.lite.common.core.domain.R;
import com.lite.common.core.domain.TableDataInfo;
import com.lite.system.domain.SysOperLog;
import com.lite.system.service.ISysOperLogService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 操作日志 Controller
 */
@RestController
@RequestMapping("/system/operlog")
public class SysOperLogController extends BaseController {

    private final ISysOperLogService operLogService;

    public SysOperLogController(ISysOperLogService operLogService) {
        this.operLogService = operLogService;
    }

    /** 分页列表 */
    @GetMapping("/list")
    @PreAuthorize("@ss.hasPermi('system:operlog:list')")
    public TableDataInfo<SysOperLog> list(SysOperLog operLog) {
        return getDataTable(operLogService.selectOperLogList(operLog, startPage()));
    }

    /** 删除 */
    @DeleteMapping("/{operIds}")
    @PreAuthorize("@ss.hasPermi('system:operlog:remove')")
    public R<Void> remove(@PathVariable Long[] operIds) {
        operLogService.deleteOperLogByIds(operIds);
        return R.ok();
    }

    /** 清空 */
    @DeleteMapping("/clean")
    @PreAuthorize("@ss.hasPermi('system:operlog:remove')")
    public R<Void> clean() {
        operLogService.cleanOperLog();
        return R.ok();
    }
}
