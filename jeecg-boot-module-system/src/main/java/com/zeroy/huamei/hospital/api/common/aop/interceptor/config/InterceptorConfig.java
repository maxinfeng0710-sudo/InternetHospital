package com.zeroy.huamei.hospital.api.common.aop.interceptor.config;

import com.zeroy.huamei.hospital.api.common.aop.interceptor.SecurityInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class InterceptorConfig implements WebMvcConfigurer {

    @Bean
    public SecurityInterceptor setSecurityInterceptor() {
        return new SecurityInterceptor();
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(setSecurityInterceptor())
                .addPathPatterns("/openApi/**")
                .addPathPatterns("/api/weiBao/**");
                //.excludePathPatterns("/openApi/hello");
        WebMvcConfigurer.super.addInterceptors(registry);

    }
}
