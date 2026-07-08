package com.zeroy.huamei.hospital.api.common.aop.filter.config;

import com.zeroy.huamei.hospital.api.common.aop.filter.ReplaceStreamFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import javax.servlet.Filter;

@Component
public class FilterConfig {
    /**
     * 注册过滤器
     */
    @Bean
    public FilterRegistrationBean<Filter> registration() {
        FilterRegistrationBean<Filter> registration = new FilterRegistrationBean<>();
        registration.setFilter(openApiFilter());
        registration.addUrlPatterns("/openApi/*");
        registration.addUrlPatterns("/api/weiBao/*");
        registration.setName("openApiFilter");
        return registration;
    }

    /**
     * 实例化openApiFilter
     */
    public Filter openApiFilter() {
        return new ReplaceStreamFilter();
    }
}
