package com.lite.framework.aspectj;

import com.alibaba.fastjson2.JSON;
import com.lite.common.annotation.Log;
import com.lite.framework.security.SecurityUtils;
import com.lite.framework.web.domain.LoginUser;
import com.lite.system.domain.SysOperLog;
import com.lite.system.service.ISysOperLogService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 操作日志 AOP 切面 —— 拦截 @Log 注解的方法，自动记录操作日志
 */
@Aspect
@Component
public class LogAspect {

    private static final Logger log = LoggerFactory.getLogger(LogAspect.class);

    /** 不可序列化的对象类型 */
    private static final Set<String> EXCLUDE_TYPES = Set.of(
            "HttpServletRequest", "HttpServletResponse", "BindingResult",
            "MultipartFile", "HttpSession", "InputStream", "OutputStream"
    );

    /** 敏感字段 */
    private static final Set<String> SENSITIVE_FIELDS = Set.of(
            "password", "oldPassword", "newPassword", "confirmPassword", "pwd", "secret"
    );

    private final ISysOperLogService operLogService;

    public LogAspect(ISysOperLogService operLogService) {
        this.operLogService = operLogService;
    }

    @Around("@annotation(controllerLog)")
    public Object around(ProceedingJoinPoint point, Log controllerLog) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object result = null;
        int status = 0;    // 0 成功, 1 失败
        String errorMsg = "";

        try {
            result = point.proceed();
            return result;
        } catch (Throwable e) {
            status = 1;
            errorMsg = e.getMessage();
            if (errorMsg != null && errorMsg.length() > 2000) {
                errorMsg = errorMsg.substring(0, 2000);
            }
            throw e;
        } finally {
            try {
                long costTime = System.currentTimeMillis() - startTime;
                SysOperLog operLog = new SysOperLog();
                operLog.setTitle(controllerLog.title());
                operLog.setBusinessType(controllerLog.businessType().code());
                operLog.setOperatorType(controllerLog.operatorType().code());
                operLog.setStatus(status);
                operLog.setErrorMsg(errorMsg);
                operLog.setOperTime(LocalDateTime.now());

                // 操作人信息
                LoginUser loginUser = SecurityUtils.getLoginUser();
                if (loginUser != null) {
                    operLog.setOperName(loginUser.getUsername());
                    // deptName 可从 user 扩展字段取，暂留空
                }

                // 方法信息
                MethodSignature signature = (MethodSignature) point.getSignature();
                Method method = signature.getMethod();
                operLog.setMethod(method.getDeclaringClass().getName() + "." + method.getName());
                operLog.setRequestMethod(getRequestMethod(point));

                // 请求 URL
                operLog.setOperUrl(getRequestUrl(point));

                // 请求参数（过滤 + 脱敏）
                if (controllerLog.isSaveRequestData()) {
                    operLog.setOperParam(getOperParam(point));
                }

                // 响应结果
                if (controllerLog.isSaveResponseData() && status == 0 && result != null) {
                    operLog.setJsonResult(truncate(JSON.toJSONString(result), 2000));
                }

                operLogService.insertOperlog(operLog);
            } catch (Exception e) {
                log.error("记录操作日志异常", e);
            }
        }
    }

    /** 获取请求参数，过滤不可序列化对象并脱敏 */
    private String getOperParam(ProceedingJoinPoint point) {
        Object[] args = point.getArgs();
        if (args == null || args.length == 0) return "";

        List<Object> filteredArgs = new ArrayList<>();
        for (Object arg : args) {
            if (arg == null) continue;
            String className = arg.getClass().getSimpleName();
            if (EXCLUDE_TYPES.stream().anyMatch(className::contains)) continue;
            if (arg instanceof HttpServletRequest || arg instanceof HttpServletResponse) continue;
            if (arg instanceof MultipartFile) continue;
            filteredArgs.add(arg);
        }

        if (filteredArgs.isEmpty()) return "";

        if (filteredArgs.size() == 1) {
            Object arg = filteredArgs.get(0);
            return truncate(desensitize(arg), 2000);
        }

        // 多个参数用 , 分隔
        StringBuilder sb = new StringBuilder();
        for (Object arg : filteredArgs) {
            sb.append(desensitize(arg)).append(", ");
        }
        return truncate(sb.toString(), 2000);
    }

    /** JSON 脱敏：替换 password 等敏感字段为 *** */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private String desensitize(Object obj) {
        if (obj == null) return "null";
        if (obj instanceof String || obj instanceof Number || obj instanceof Boolean) {
            return obj.toString();
        }
        try {
            String json = JSON.toJSONString(obj);
            Object parsed = JSON.parse(json);
            if (parsed instanceof Map map) {
                // 浅层脱敏：收集 key 后再遍历，避免并发修改
                Set<String> keysToCheck = new HashSet<>();
                for (Object k : map.keySet()) {
                    keysToCheck.add(String.valueOf(k));
                }
                for (String key : keysToCheck) {
                    if (SENSITIVE_FIELDS.contains(key) || key.toLowerCase().contains("password")) {
                        map.put(key, "***");
                    }
                }
                return JSON.toJSONString(map);
            }
            return truncate(json, 500);
        } catch (Exception e) {
            return obj.toString();
        }
    }

    private String getRequestMethod(ProceedingJoinPoint point) {
        try {
            Object[] args = point.getArgs();
            if (args != null) {
                for (Object arg : args) {
                    if (arg instanceof HttpServletRequest request) {
                        return request.getMethod();
                    }
                }
            }
        } catch (Exception ignored) {}
        return "";
    }

    private String getRequestUrl(ProceedingJoinPoint point) {
        try {
            Object[] args = point.getArgs();
            if (args != null) {
                for (Object arg : args) {
                    if (arg instanceof HttpServletRequest request) {
                        String query = request.getQueryString();
                        return request.getRequestURI() + (query != null ? "?" + query : "");
                    }
                }
            }
        } catch (Exception ignored) {}
        return "";
    }

    private String truncate(String str, int maxLen) {
        if (str == null) return "";
        return str.length() <= maxLen ? str : str.substring(0, maxLen);
    }
}
