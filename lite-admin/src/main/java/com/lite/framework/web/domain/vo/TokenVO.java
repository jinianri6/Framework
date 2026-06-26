package com.lite.framework.web.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 登录响应 VO
 */
@Data
@AllArgsConstructor
public class TokenVO {
    private String token;
}
