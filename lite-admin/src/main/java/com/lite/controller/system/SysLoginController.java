package com.lite.controller.system;

import com.lite.common.core.domain.R;
import com.lite.common.enums.ResultCode;
import com.lite.framework.security.SecurityUtils;
import com.lite.framework.web.domain.LoginUser;
import com.lite.framework.web.domain.LoginBody;
import com.lite.framework.web.domain.vo.LoginUserInfoVO;
import com.lite.framework.web.domain.vo.TokenVO;
import com.lite.framework.security.service.SysLoginService;
import com.lite.system.domain.SysMenu;
import com.lite.system.service.ISysMenuService;
import com.lite.system.domain.vo.RouterVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;

/**
 * 登录/登出/用户信息 Controller
 */
@RestController
public class SysLoginController {

    private final SysLoginService loginService;
    private final ISysMenuService menuService;

    public SysLoginController(SysLoginService loginService, ISysMenuService menuService) {
        this.loginService = loginService;
        this.menuService = menuService;
    }

    @PostMapping("/login")
    public R<TokenVO> login(@RequestBody LoginBody loginBody) {
        String token = loginService.login(loginBody);
        return R.ok(new TokenVO(token));
    }

    @PostMapping("/logout")
    public R<Void> logout() {
        return R.ok();
    }

    @GetMapping("/getInfo")
    public R<LoginUserInfoVO> getInfo() {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser == null) {
            return R.fail(ResultCode.UNAUTHORIZED);
        }

        LoginUserInfoVO.UserInfo userInfo = new LoginUserInfoVO.UserInfo();
        userInfo.setUserId(loginUser.getUser().getUserId());
        userInfo.setUserName(loginUser.getUsername());
        userInfo.setNickName(loginUser.getUser().getNickName());
        userInfo.setAvatar(loginUser.getUser().getAvatar());
        userInfo.setDeptId(loginUser.getUser().getDeptId());

        LoginUserInfoVO infoVo = new LoginUserInfoVO();
        infoVo.setUser(userInfo);
        infoVo.setRoles(Set.of("admin"));
        infoVo.setPermissions(loginUser.getPermissions() != null ? loginUser.getPermissions() : Set.of());

        return R.ok(infoVo);
    }

    @GetMapping("/getRouters")
    public R<List<RouterVO>> getRouters() {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser == null) {
            return R.fail(ResultCode.UNAUTHORIZED);
        }
        List<SysMenu> menuTree = menuService.selectMenuTreeByUserId(loginUser.getUser().getUserId());
        List<RouterVO> routers = menuService.buildRouters(menuTree);
        return R.ok(routers);
    }
}
