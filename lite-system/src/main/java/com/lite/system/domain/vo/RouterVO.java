package com.lite.system.domain.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;

/**
 * 前端路由 VO
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RouterVO {

    /** 路由名称（PascalCase） */
    private String name;

    /** 路由路径 */
    private String path;

    /** 是否隐藏 */
    private Boolean hidden;

    /** 重定向 */
    private String redirect;

    /** 组件路径 */
    private String component;

    /** 子路由 */
    private List<RouterVO> children;

    /** 路由元信息 */
    private MetaVO meta;

    @Data
    public static class MetaVO {
        private String title;
        private String icon;
        private Boolean noCache;
        private String link;
    }
}
