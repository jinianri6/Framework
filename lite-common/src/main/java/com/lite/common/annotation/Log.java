package com.lite.common.annotation;

import com.lite.common.enums.BusinessType;
import com.lite.common.enums.OperatorType;

import java.lang.annotation.*;

/**
 * 操作日志注解 —— 标注在 Controller 方法上即可自动记录操作日志
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Log {

    /** 模块标题 */
    String title() default "";

    /** 业务类型 */
    BusinessType businessType() default BusinessType.OTHER;

    /** 操作类别 */
    OperatorType operatorType() default OperatorType.MANAGE;

    /** 是否保存请求参数 */
    boolean isSaveRequestData() default true;

    /** 是否保存响应结果 */
    boolean isSaveResponseData() default true;
}
