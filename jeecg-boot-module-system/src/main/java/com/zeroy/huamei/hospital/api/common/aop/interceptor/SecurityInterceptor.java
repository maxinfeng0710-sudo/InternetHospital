package com.zeroy.huamei.hospital.api.common.aop.interceptor;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.zeroy.huamei.hospital.api.common.aop.annotation.SecurityParameter;
import com.zeroy.huamei.hospital.api.common.aop.filter.wrapper.RequestWrapper;
import com.zeroy.huamei.hospital.api.common.dto.OpenApiResult;
import com.zeroy.huamei.hospital.api.common.exception.OpenApiException;
import com.zeroy.huamei.hospital.api.common.util.OpenApiAES;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.web.servlet.ShiroHttpServletRequest;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
@Slf4j
public class SecurityInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        log.info("SecurityInterceptor-preHandle");
        log.info("request.getClass().getName():{}", request.getClass().getName());
        log.info("request.getMethod():{}", request.getMethod());
        // 如果不是映射到方法直接通过
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        String httpMethod = request.getMethod();
        //  不拦截get请求
        if (httpMethod.equals("GET")) {
            return true;
        } else if (httpMethod.equals("POST")) {
            log.info("request.getContentType():{}", request.getContentType());
            log.info("request.getRequestURI():{}", request.getRequestURI());
            //如果类型不是json 就放行
            if (request.getContentType() == null || !request.getContentType().contains(MediaType.APPLICATION_JSON_VALUE))
                return true;
        }

        //对没有要求加密的post请求也不拦截
        HandlerMethod handlerMethod = (HandlerMethod) handler;
        SecurityParameter serializedField = handlerMethod.getMethodAnnotation(SecurityParameter.class);
        //如果没有用加密注解， 就直接放行。
        if (serializedField == null) {
            return true;
        }
        boolean isDecode = serializedField.inDecode();
        if (isDecode) {
            ShiroHttpServletRequest req = (ShiroHttpServletRequest) request;
            RequestWrapper requestWrapper = (RequestWrapper) req.getRequest();
            String jsonParamBody = requestWrapper.getBodyString();
            JSONObject obj = JSON.parseObject(jsonParamBody);
            log.info("解密前 " + obj.toJSONString());
            String jsonStr = OpenApiAES.decode(obj.getString("data"));
            if (jsonStr == null) {
                throw new OpenApiException(OpenApiResult.CODE_FAIL_DECODE_ERROR);
            }
            JSONObject body = JSONObject.parseObject(jsonStr);
            log.info("解密后 " + body.toJSONString());
            requestWrapper.setBody(body.toJSONString());
        }
        return true;
    }
}
