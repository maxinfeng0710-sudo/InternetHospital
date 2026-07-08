package com.zeroy.huamei.hospital.api.common.aop.aspect;

import com.alibaba.fastjson.JSONObject;
import com.zeroy.huamei.hospital.api.common.aop.annotation.RpcLog;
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
 * @author lty
 */
@Aspect
@Component
@Slf4j
@AllArgsConstructor
public class RpcLogAspect {

    //private final IResponseLogService logService;

    private final IApiLogService apiLogService;

    //@Pointcut("@annotation(com.zeroy.huamei.hospital.api.common.aop.annotation.RpcLog)")
    //public void logCut() {
    //
    //}
    //
    //@AfterReturning(value = "logCut()", returning = "rvt")
    //public void saveRpcLog(JoinPoint joinPoint, Object rvt) {
    //    //从切面织入点处通过反射机制获取织入点处的方法
    //    MethodSignature signature = (MethodSignature) joinPoint.getSignature();
    //    //获取切入点所在的方法
    //    Method method = signature.getMethod();
    //    //获取操作
    //    RpcLog rpc = method.getAnnotation(RpcLog.class);
    //    if (rpc == null) {
    //        return;
    //    }
    //    //获取请求的类名
    //    String className = joinPoint.getTarget().getClass().getName();
    //    //获取请求的方法名
    //    String methodName = method.getName();
    //    // log.info("method:{}.{}", className, methodName);
    //    //请求的参数
    //    Object[] args = joinPoint.getArgs();
    //    //将参数所在的数组转换成json
    //    JSONObject jsonParams = new JSONObject();
    //    for (Object arg : args) {
    //        jsonParams.putAll(((JSONObject) JSON.toJSON(arg)));
    //    }
    //    logService.saveLog(className + "." + methodName, jsonParams.toJSONString(), JSONObject.toJSONString(rvt), rpc.value());
    //}



    @Around("execution(public * com.zeroy.huamei.hospital.api.*.controller..*(..))")
    public Object validateParameter(ProceedingJoinPoint joinPoint) throws Throwable {
        //从切面织入点处通过反射机制获取织入点处的方法
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        //获取切入点所在的方法
        Method method = signature.getMethod();
        //获取操作
        RpcLog rpc = method.getAnnotation(RpcLog.class);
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
