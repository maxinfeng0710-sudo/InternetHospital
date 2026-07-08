package com.zeroy.huamei.common.huaweiyun.bos;


import com.zeroy.huamei.common.huaweiyun.bos.properties.HuaweiyunBOSProperties;
import com.zeroy.huamei.common.huaweiyun.bos.template.HuaweiyunBOSTemplate;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * @Author MXF
 * @Email **********@**
 * @since 2023/7/19
 */
@EnableConfigurationProperties({
        HuaweiyunBOSProperties.class
})
public class Config {
    @Bean
    public HuaweiyunBOSTemplate huaweiyunBOSTemplate(HuaweiyunBOSProperties huaweiyunBOSProperties){
        return new HuaweiyunBOSTemplate(huaweiyunBOSProperties);
    }
}
