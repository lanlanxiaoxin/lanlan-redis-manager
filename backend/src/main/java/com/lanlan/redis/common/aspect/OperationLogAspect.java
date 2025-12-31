package com.lanlan.redis.common.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lanlan.redis.common.annotation.OperationLog;
import com.lanlan.redis.common.entity.OperationLogEntity;
import com.lanlan.redis.common.service.OperationLogService;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;

/**
 * 操作日志切面
 *
 * @author lanlan
 */
@Slf4j
@Aspect
@Component
public class OperationLogAspect {

    @Autowired
    private OperationLogService operationLogService;

    @Autowired
    private ObjectMapper objectMapper;

    @Pointcut("@annotation(com.lanlan.redis.common.annotation.OperationLog)")
    public void logPointCut() {
    }

    @Around("logPointCut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long beginTime = System.currentTimeMillis();
        Object result = null;
        Throwable exception = null;

        try {
            // 执行方法
            result = point.proceed();
            return result;
        } catch (Throwable e) {
            exception = e;
            throw e;
        } finally {
            try {
                // 执行时长(毫秒)
                long time = System.currentTimeMillis() - beginTime;

                // 保存日志
                saveLog(point, result, exception, time);
            } catch (Exception e) {
                log.error("保存操作日志异常", e);
            }
        }
    }

    private void saveLog(ProceedingJoinPoint point, Object result, Throwable exception, long time) {
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();

        OperationLogEntity logEntity = new OperationLogEntity();

        // 获取操作日志注解
        OperationLog operationLog = method.getAnnotation(OperationLog.class);
        if (operationLog != null) {
            // 操作描述
            logEntity.setOperation(operationLog.value());
        }

        // 获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserDetails) {
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            logEntity.setUsername(userDetails.getUsername());
        }

        // 方法名
        String className = point.getTarget().getClass().getName();
        String methodName = signature.getName();
        logEntity.setMethod(className + "." + methodName + "()");

        // 请求参数
        try {
            Object[] args = point.getArgs();
            String params = objectMapper.writeValueAsString(args);
            // 限制参数长度
            if (params.length() > 2000) {
                params = params.substring(0, 2000) + "...";
            }
            logEntity.setParams(params);
        } catch (Exception e) {
            log.error("解析请求参数失败", e);
            logEntity.setParams("");
        }

        // 返回结果
        try {
            if (exception != null) {
                logEntity.setResult("异常: " + exception.getMessage());
            } else if (result != null) {
                String resultStr = objectMapper.writeValueAsString(result);
                // 限制结果长度
                if (resultStr.length() > 2000) {
                    resultStr = resultStr.substring(0, 2000) + "...";
                }
                logEntity.setResult(resultStr);
            }
        } catch (Exception e) {
            log.error("解析返回结果失败", e);
            logEntity.setResult("");
        }

        // IP地址
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                logEntity.setIp(getIpAddress(request));
            }
        } catch (Exception e) {
            log.error("获取IP地址失败", e);
        }

        // 异步保存日志
        operationLogService.saveLog(logEntity);
    }

    /**
     * 获取IP地址
     */
    private String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}

