package com.zeroy.huamei.hospital.api.common.aop.aspect;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.zeroy.huamei.hospital.api.common.dto.BaseDTO;
import com.zeroy.huamei.hospital.api.common.dto.OpenApiResult;
import com.zeroy.huamei.hospital.api.common.dto.RequestHeaderDTO;
import com.zeroy.huamei.hospital.api.common.util.SignUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.jeecg.common.util.RedisUtil;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;


/**
 * OpenApi请求头校验以及签名校验。验证通过后将appId加入业务参数
 *
 * @author lty
 */
@Component
@Aspect
@Slf4j
@RequiredArgsConstructor
public class ValidatorAspect {

    private final RedisUtil redisUtil;

    private static final String REDIS_KEY = "OPENAPI:NONCE:";

    @Around("execution(public * com.zeroy.huamei.hospital.api.common.controller..*(..))")
    public Object validateParameter(ProceedingJoinPoint joinPoint) throws Throwable {
        // 取出请求头
        ServletRequestAttributes sra = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = sra.getRequest();
        RequestHeaderDTO header = new RequestHeaderDTO(request);

        // 取出请求体
        JSONObject requestBody = new JSONObject();
        BaseDTO openApiDTO = null;
        Object[] args = joinPoint.getArgs();
        for (Object arg : args) {
            log.info(arg.getClass().getName());
            if (arg instanceof BaseDTO) {
                requestBody = JSONObject.parseObject(JSONObject.toJSONString(arg));
                openApiDTO = (BaseDTO) arg;
            }
        }

        // 参数校验
        log.info(requestBody.toJSONString());
        int code = this.checkHeaderAndSign(header, requestBody);
        if (code != OpenApiResult.CODE_SUCCESS) {
            return OpenApiResult.fail(code);
        }

        // 将appId赋值传进业务方法
        if (openApiDTO != null) {
            log.info("渠道号：{}", header.getAppId());
            openApiDTO.setAppId(header.getAppId());
        }

        return joinPoint.proceed();
    }

    private int checkHeaderAndSign(RequestHeaderDTO header, JSONObject dto) {
        // 非空校验
        if (StrUtil.isBlank(header.getAppId())) {
            return OpenApiResult.CODE_FAIL_PARAM_MISSING;
        }
        if (header.getTimestamp() == null) {
            return OpenApiResult.CODE_FAIL_PARAM_MISSING;
        }
        if (StrUtil.isBlank(header.getNonce())) {
            return OpenApiResult.CODE_FAIL_PARAM_MISSING;
        }
        if (StrUtil.isBlank(header.getSign())) {
            return OpenApiResult.CODE_FAIL_PARAM_MISSING;
        }

        // 防过期校验，30秒有效
        if (System.currentTimeMillis() - header.getTimestamp() > 30 * 1000) {
            return OpenApiResult.CODE_FAIL_REQUEST_EXPIRED;
        }
        // 防重放校验
        if (redisUtil.hasKey(REDIS_KEY + header.getNonce())) {
            return OpenApiResult.CODE_FAIL_NONCE_EXPIRED;
        }
        redisUtil.set(REDIS_KEY + header.getNonce(), "", 60);

        String sign = SignUtil.generateSign(header, JSONObject.parseObject(JSONObject.toJSONString(dto)));
        if (!header.getSign().equals(sign)) {
            return OpenApiResult.CODE_FAIL_SIGN_ERROR;
        }

        return OpenApiResult.CODE_SUCCESS;
    }


}
