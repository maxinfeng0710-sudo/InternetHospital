package com.zeroy.huamei.hospital.log.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import org.aspectj.lang.ProceedingJoinPoint;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;

@Data
@TableName("api_log")
public class ApiLog {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    // 被请求的类名
    private String clazz;
    // 被请求的方法名
    private String method;
    // 请求头
    private String header;
    // 请求体
    private String body;
    // 请求地址
    private String requestUrl;
    // 请求来源
    private String ip;
    // 返回
    private String response;
    // 创建时间
    private Date createTime;

    public ApiLog(ProceedingJoinPoint joinPoint, HttpServletRequest request) {
        this.clazz = joinPoint.getSignature().getDeclaringTypeName();
        this.method = joinPoint.getSignature().getName();
        this.requestUrl = request.getRequestURL().toString();
        this.ip = getIpAddr(request);
        this.createTime = new Date();
    }

    private String getIpAddr(HttpServletRequest request) {
        String ip = request.getHeader("x-forwarded-for");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
