package com.lite.common.utils;

import cn.hutool.core.util.StrUtil;

/**
 * 字符串工具类 —— 基于 Hutool StrUtil 扩展
 */
public class StringUtils extends StrUtil {

    /**
     * 判断字符串是否为空
     */
    public static boolean isEmpty(CharSequence cs) {
        return !isNotEmpty(cs);
    }

    /**
     * 判断字符串是否不为空
     */
    public static boolean isNotEmpty(CharSequence cs) {
        return StrUtil.isNotBlank(cs);
    }

    /**
     * 下划线转驼峰（大写开头）
     */
    public static String toCamelCase(String str) {
        return StrUtil.toCamelCase(str);
    }

    /**
     * 驼峰转下划线
     */
    public static String toUnderlineCase(String str) {
        return StrUtil.toUnderlineCase(str);
    }

    /**
     * 判断字符串是否在指定数组中
     */
    public static boolean inStringIgnoreCase(String str, String... strs) {
        if (str != null && strs != null) {
            for (String s : strs) {
                if (str.equalsIgnoreCase(s.trim())) {
                    return true;
                }
            }
        }
        return false;
    }
}
