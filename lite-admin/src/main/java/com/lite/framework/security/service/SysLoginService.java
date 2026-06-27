package com.lite.framework.security.service;

import cn.hutool.http.useragent.UserAgent;
import cn.hutool.http.useragent.UserAgentUtil;
import com.lite.common.enums.ResultCode;
import com.lite.common.exception.ServiceException;
import com.lite.framework.utils.IpAddressUtils;
import com.lite.framework.utils.IpUtils;
import com.lite.framework.web.domain.LoginBody;
import com.lite.framework.web.domain.LoginUser;
import com.lite.system.domain.SysLogininfor;
import com.lite.system.service.ISysLogininforService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

/**
 * 登录服务
 */
@Service
public class SysLoginService {

    private static final Logger log = LoggerFactory.getLogger(SysLoginService.class);

    private final TokenService tokenService;
    private final AuthenticationManager authenticationManager;
    private final ISysLogininforService logininforService;

    public SysLoginService(TokenService tokenService,
                           AuthenticationManager authenticationManager,
                           ISysLogininforService logininforService) {
        this.tokenService = tokenService;
        this.authenticationManager = authenticationManager;
        this.logininforService = logininforService;
    }

    /**
     * 用户登录 —— 认证并签发 Token
     */
    public String login(LoginBody loginBody) {
        String username = loginBody.getUsername();
        try {
            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(username, loginBody.getPassword());
            Authentication auth = authenticationManager.authenticate(authToken);
            LoginUser loginUser = (LoginUser) auth.getPrincipal();
            String token = tokenService.createToken(loginUser);
            // 记录登录成功日志
            recordLoginLog(username, "0", "登录成功");
            return token;
        } catch (InternalAuthenticationServiceException e) {
            if (e.getCause() instanceof ServiceException se) {
                recordLoginLog(username, "1", se.getMessage());
                throw se;
            }
            recordLoginLog(username, "1", ResultCode.LOGIN_FAIL.msg());
            throw new ServiceException(ResultCode.LOGIN_FAIL.code(), ResultCode.LOGIN_FAIL.msg());
        } catch (AuthenticationException e) {
            recordLoginLog(username, "1", ResultCode.LOGIN_FAIL.msg());
            throw new ServiceException(ResultCode.LOGIN_FAIL.code(), ResultCode.LOGIN_FAIL.msg());
        }
    }

    /**
     * 记录登录日志
     */
    private void recordLoginLog(String username, String status, String msg) {
        try {
            HttpServletRequest request = getRequest();
            if (request == null) return;

            String userAgent = request.getHeader("User-Agent");
            UserAgent ua = UserAgentUtil.parse(userAgent);

            SysLogininfor logininfor = new SysLogininfor();
            logininfor.setUserName(username);
            logininfor.setIpaddr(IpUtils.getIpAddr(request));
            logininfor.setLoginLocation(IpAddressUtils.getRealAddressByIP(logininfor.getIpaddr()));
            logininfor.setStatus(status);
            logininfor.setMsg(msg);
            logininfor.setLoginTime(LocalDateTime.now());
            logininfor.setBrowser(ua.getBrowser().getName() + " " + ua.getVersion());
            logininfor.setOs(ua.getOs().getName() + " " + ua.getOsVersion());
            logininforService.insertLogininfor(logininfor);
        } catch (Exception e) {
            log.warn("登录日志记录失败: {}", e.getMessage());
        }
    }

    private HttpServletRequest getRequest() {
        ServletRequestAttributes attrs =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attrs != null ? attrs.getRequest() : null;
    }
}
