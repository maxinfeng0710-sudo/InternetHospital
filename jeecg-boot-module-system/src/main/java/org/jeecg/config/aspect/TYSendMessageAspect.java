package org.jeecg.config.aspect;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.jeecg.common.aspect.annotation.TYSendMessage;
import com.zeroy.huamei.hospital.zeroyTelephoneMaintenance.service.ITelephoneMaintenanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.lang.reflect.Method;

/**
 * 京东接口日志，切面处理类
 *
 * @Author checkCode
 * @email qyw
 * @Date 20240411
 */
@Aspect
@Component
@Slf4j
public class TYSendMessageAspect {

    @Autowired
    private ITelephoneMaintenanceService telephoneMaintenanceService;

    @Pointcut("@annotation(org.jeecg.common.aspect.annotation.TYSendMessage)")
    public void tySendMessageAspect() {}

    @AfterReturning(pointcut = "tySendMessageAspect()", returning = "result")
    public void checkCode(JoinPoint joinPoint, Object result) {
        try {
            if (result instanceof JSONObject) {
                JSONObject jsonObject = (JSONObject) result;
                int code = jsonObject.getIntValue("code");
                if (code != 0) {
                    log.info("京东下单接口异常通知：{}", jsonObject);
                    String type = this.getAnnotation(joinPoint);
                    if(!StringUtils.isEmpty(type)){
                        telephoneMaintenanceService.sendToCustomerService(jsonObject.getString("subMsg"), type);
                    }
                }
            }
        }catch (Exception e){
            log.error("京东下单异常：{}" , e.getMessage());
        }finally {
            log.info("京东下单调用！");
        }
    }

    private String getAnnotation(JoinPoint joinPoint) throws NoSuchMethodException {
        //1.2获取目标方法对象
        Class<?> targetCls=joinPoint.getTarget().getClass();
        //1.2.1 获取方法签名信息从而获取方法名和参数类型
        Signature signature=joinPoint.getSignature();
        //1.2.1.1将方法签名强转成MethodSignature类型，方便调用
        MethodSignature ms= (MethodSignature)signature;
        //1.2.2通过字节码对象以及方法签名获取目标方法对象
        Method targetMethod=targetCls.getDeclaredMethod(ms.getName(),ms.getParameterTypes());
        //1.2.3 获取方法上的自定义requiredLog注解
        TYSendMessage requiredLog=targetMethod.getAnnotation(TYSendMessage.class);
        //1.2.4 获取自定义注解中operation属性的值
        return requiredLog.type();
    }

}
