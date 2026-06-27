package com.lite.controller.system;

import com.lite.common.core.BaseController;
import com.lite.common.core.domain.R;
import com.lite.common.core.domain.TableDataInfo;
import com.lite.system.domain.SysLogininfor;
import com.lite.system.service.ISysLogininforService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 登录日志 Controller
 */
@RestController
@RequestMapping("/system/logininfor")
public class SysLogininforController extends BaseController {

    private final ISysLogininforService logininforService;

    public SysLogininforController(ISysLogininforService logininforService) {
        this.logininforService = logininforService;
    }

    /** 分页列表 */
    @GetMapping("/list")
    @PreAuthorize("@ss.hasPermi('system:logininfor:list')")
    public TableDataInfo<SysLogininfor> list(SysLogininfor logininfor) {
        return getDataTable(logininforService.selectLogininforList(logininfor, startPage()));
    }

    /** 删除 */
    @DeleteMapping("/{infoIds}")
    @PreAuthorize("@ss.hasPermi('system:logininfor:remove')")
    public R<Void> remove(@PathVariable Long[] infoIds) {
        logininforService.deleteLogininforByIds(infoIds);
        return R.ok();
    }

    /** 清空 */
    @DeleteMapping("/clean")
    @PreAuthorize("@ss.hasPermi('system:logininfor:remove')")
    public R<Void> clean() {
        logininforService.cleanLogininfor();
        return R.ok();
    }
}
