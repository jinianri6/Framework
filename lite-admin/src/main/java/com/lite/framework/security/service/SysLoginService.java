package com.lite.framework.security.service;

import com.lite.common.enums.ResultCode;
import com.lite.common.exception.ServiceException;
import com.lite.framework.web.domain.LoginUser;
import com.lite.framework.web.domain.LoginBody;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

/**
 * 登录服务
 */
@Service
public class SysLoginService {

    private final TokenService tokenService;
    private final AuthenticationManager authenticationManager;

    public SysLoginService(TokenService tokenService, AuthenticationManager authenticationManager) {
        this.tokenService = tokenService;
        this.authenticationManager = authenticationManager;
    }

    /**
     * 用户登录 —— 认证并签发 Token
     */
    public String login(LoginBody loginBody) {
        try {
            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(loginBody.getUsername(), loginBody.getPassword());
            Authentication auth = authenticationManager.authenticate(authToken);
            LoginUser loginUser = (LoginUser) auth.getPrincipal();
            return tokenService.createToken(loginUser);
        } catch (InternalAuthenticationServiceException e) {
            // UserDetailsServiceImpl 抛出的非 UsernameNotFoundException（如账号停用）会被包装在这里
            if (e.getCause() instanceof ServiceException se) {
                throw se;
            }
            throw new ServiceException(ResultCode.LOGIN_FAIL.code(), ResultCode.LOGIN_FAIL.msg());
        } catch (AuthenticationException e) {
            // BadCredentialsException（密码错）、UsernameNotFoundException（用户不存在）等
            throw new ServiceException(ResultCode.LOGIN_FAIL.code(), ResultCode.LOGIN_FAIL.msg());
        }
    }
}
