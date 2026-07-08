package com.zeroy.huamei.hospital.api.common.aop.aspect;

import com.alibaba.fastjson.JSONObject;
import com.zeroy.huamei.hospital.api.common.aop.annotation.RpcApiLog;
import com.zeroy.huamei.hospital.api.common.dto.BaseDTO;
import com.zeroy.huamei.hospital.api.common.dto.RequestHeaderDTO;
import com.zeroy.huamei.hospital.api.jingDong.dto.JDTranceDTO;
import com.zeroy.huamei.hospital.api.weiBao.dto.PayNotifyDTO;
import com.zeroy.huamei.hospital.log.entity.ApiLog;
import com.zeroy.huamei.hospital.log.service.IApiLogService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;

/**
 * @author qyw
 */
@Aspect
@Component
@Slf4j
@AllArgsConstructor
public class RpcApiLogAspect {

    private final IApiLogService apiLogService;


    @Around("execution(public * com.zeroy.huamei.hospital.api.yaoFangWang.util.HhzkApiClient.*(..))")
    public Object validateParameter(ProceedingJoinPoint joinPoint) throws Throwable {
        //从切面织入点处通过反射机制获取织入点处的方法
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        //获取切入点所在的方法
        Method method = signature.getMethod();
        //获取操作
        RpcApiLog rpc = method.getAnnotation(RpcApiLog.class);
        if (rpc == null) {
            return joinPoint.proceed();
        }
        // 取出请求头
        ServletRequestAttributes sra = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = sra.getRequest();
        RequestHeaderDTO header = new RequestHeaderDTO(request);

        // 取出请求体
        JSONObject requestBody = new JSONObject();
        Object[] args = joinPoint.getArgs();
        for (Object arg : args) {
            log.info(arg.getClass().getName());
            if (arg instanceof BaseDTO) {
                requestBody = JSONObject.parseObject(JSONObject.toJSONString(arg));
                BaseDTO openApiDTO = (BaseDTO) arg;
                // 将appId赋值传进业务方法
                log.info("渠道号：{}", header.getAppId());
                openApiDTO.setAppId(header.getAppId());
            }
            if (arg instanceof JDTranceDTO) {
                requestBody = JSONObject.parseObject(JSONObject.toJSONString(arg));
            }
            if (arg instanceof PayNotifyDTO) {
                requestBody = JSONObject.parseObject(JSONObject.toJSONString(arg));
            }
            if (arg instanceof String) {
                try {
                    requestBody = JSONObject.parseObject(arg.toString());
                }catch (Exception e){
                    log.info("部分数据过滤：{}" , arg);
                    requestBody.put("WB" , arg);
                }
            }
        }

        Object res = joinPoint.proceed();
        ApiLog apiLog = new ApiLog(joinPoint, request);
        apiLog.setHeader(header.toString());
        requestBody.remove("appId");
        apiLog.setBody(requestBody.toJSONString());
        apiLog.setResponse(JSONObject.toJSONString(res));
        apiLogService.save(apiLog);

        return res;
    }

}
