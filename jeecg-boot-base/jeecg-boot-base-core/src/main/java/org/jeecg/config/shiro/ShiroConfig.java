package org.jeecg.config.shiro;

import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.mgt.DefaultSessionStorageEvaluator;
import org.apache.shiro.mgt.DefaultSubjectDAO;
import org.apache.shiro.mgt.SecurityManager;
import org.apache.shiro.spring.LifecycleBeanPostProcessor;
import org.apache.shiro.spring.security.interceptor.AuthorizationAttributeSourceAdvisor;
import org.apache.shiro.spring.web.ShiroFilterFactoryBean;
import org.apache.shiro.web.mgt.DefaultWebSecurityManager;
import org.crazycake.shiro.IRedisManager;
import org.crazycake.shiro.RedisCacheManager;
import org.crazycake.shiro.RedisClusterManager;
import org.crazycake.shiro.RedisManager;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.config.shiro.filters.CustomShiroFilterFactoryBean;
import org.jeecg.config.shiro.filters.JwtFilter;
import org.springframework.aop.framework.autoproxy.DefaultAdvisorAutoProxyCreator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.core.env.Environment;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.util.StringUtils;
import redis.clients.jedis.HostAndPort;
import redis.clients.jedis.JedisCluster;

import javax.annotation.Resource;
import javax.servlet.Filter;
import java.util.*;

/**
 * @author: Scott
 * @date: 2018/2/7
 * @description: shiro 配置类
 */

@Slf4j
@Configuration
public class ShiroConfig {

    @Value("${jeecg.shiro.excludeUrls}")
    private String excludeUrls;
    @Resource
    LettuceConnectionFactory lettuceConnectionFactory;
    @Autowired
    private Environment env;


    /**
     * Filter Chain定义说明
     *
     * 1、一个URL可以配置多个Filter，使用逗号分隔
     * 2、当设置多个过滤器时，全部验证通过，才视为通过
     * 3、部分过滤器可指定参数，如perms，roles
     */
    @Bean("shiroFilter")
    public ShiroFilterFactoryBean shiroFilter(SecurityManager securityManager) {
        CustomShiroFilterFactoryBean shiroFilterFactoryBean = new CustomShiroFilterFactoryBean();
        shiroFilterFactoryBean.setSecurityManager(securityManager);
        // 拦截器
        Map<String, String> filterChainDefinitionMap = new LinkedHashMap<String, String>();
        if(oConvertUtils.isNotEmpty(excludeUrls)){
            String[] permissionUrl = excludeUrls.split(",");
            for(String url : permissionUrl){
                filterChainDefinitionMap.put(url,"anon");
            }
        }
        // 配置不会被拦截的链接 顺序判断
        filterChainDefinitionMap.put("/sys/cas/client/validateLogin", "anon"); //cas验证登录
        filterChainDefinitionMap.put("/sys/randomImage/**", "anon"); //登录验证码接口排除
        filterChainDefinitionMap.put("/sys/checkCaptcha", "anon"); //登录验证码接口排除
        filterChainDefinitionMap.put("/sys/login", "anon"); //登录接口排除
        filterChainDefinitionMap.put("/sys/mLogin", "anon"); //登录接口排除
        filterChainDefinitionMap.put("/sys/logout", "anon"); //登出接口排除
        filterChainDefinitionMap.put("/sys/thirdLogin/**", "anon"); //第三方登录
        filterChainDefinitionMap.put("/sys/getEncryptedString", "anon"); //获取加密串
        filterChainDefinitionMap.put("/sys/sms", "anon");//短信验证码
        filterChainDefinitionMap.put("/sys/phoneLogin", "anon");//手机登录
        filterChainDefinitionMap.put("/sys/user/checkOnlyUser", "anon");//校验用户是否存在
        filterChainDefinitionMap.put("/sys/user/register", "anon");//用户注册
/*        filterChainDefinitionMap.put("/sys/user/querySysUser", "anon");//根据手机号获取用户信息*/
        filterChainDefinitionMap.put("/sys/user/phoneVerification", "anon");//用户忘记密码验证手机号
        filterChainDefinitionMap.put("/sys/user/passwordChange", "anon");//用户更改密码
        filterChainDefinitionMap.put("/auth/2step-code", "anon");//登录验证码
        filterChainDefinitionMap.put("/sys/common/static/**", "anon");//图片预览 &下载文件不限制token
        filterChainDefinitionMap.put("/sys/common/pdf/**", "anon");//pdf预览
        filterChainDefinitionMap.put("/generic/**", "anon");//pdf预览需要文件
        filterChainDefinitionMap.put("/wxpay/taiKangPay/**", "anon");//泰康支付接口
        filterChainDefinitionMap.put("/wxpay/taiKangOrderNotifyLinshi/**", "anon");//泰康回调接口--临时
        filterChainDefinitionMap.put("/wxpay/appPayMall/**", "anon");
        filterChainDefinitionMap.put("/wxpay/taiKangRefund/**", "anon");//泰康回调接口--
//        浩瀚众康官网图片验证码
        filterChainDefinitionMap.put("/**/HhztUser","anon");
        filterChainDefinitionMap.put("/**/HhztUser/login","anon");
        filterChainDefinitionMap.put("/**/HhztUser/updatePwd","anon");
//        浩瀚众康官网查询全部发布信息
        filterChainDefinitionMap.put("/**/HhzkRelease/listReleaseAllPage","anon");
        filterChainDefinitionMap.put("/", "anon");
        filterChainDefinitionMap.put("/doc.html", "anon");
        filterChainDefinitionMap.put("/**/*.js", "anon");
        filterChainDefinitionMap.put("/**/*.css", "anon");
        filterChainDefinitionMap.put("/**/*.html", "anon");
        filterChainDefinitionMap.put("/**/*.svg", "anon");
        filterChainDefinitionMap.put("/**/*.pdf", "anon");
        filterChainDefinitionMap.put("/**/*.jpg", "anon");
        filterChainDefinitionMap.put("/**/*.png", "anon");
        filterChainDefinitionMap.put("/**/*.ico", "anon");

        filterChainDefinitionMap.put("/**/*.ttf", "anon");
        filterChainDefinitionMap.put("/**/*.woff", "anon");
        filterChainDefinitionMap.put("/**/*.woff2", "anon");

        filterChainDefinitionMap.put("/druid/**", "anon");
        filterChainDefinitionMap.put("/swagger-ui.html", "anon");
        filterChainDefinitionMap.put("/swagger**/**", "anon");
        filterChainDefinitionMap.put("/webjars/**", "anon");
        filterChainDefinitionMap.put("/v2/**", "anon");

        //积木报表排除
        filterChainDefinitionMap.put("/jmreport/**", "anon");
        filterChainDefinitionMap.put("/**/*.js.map", "anon");
        filterChainDefinitionMap.put("/**/*.css.map", "anon");
        //大屏设计器排除
        filterChainDefinitionMap.put("/bigscreen/**", "anon");
//        天翼云文件上传
        filterChainDefinitionMap.put("/ZosController/**", "anon");

        //测试示例
        filterChainDefinitionMap.put("/test/bigScreen/**", "anon"); //大屏模板例子
        //filterChainDefinitionMap.put("/test/jeecgDemo/rabbitMqClientTest/**", "anon"); //MQ测试
        //filterChainDefinitionMap.put("/test/jeecgDemo/html", "anon"); //模板页面
        //filterChainDefinitionMap.put("/test/jeecgDemo/redis/**", "anon"); //redis测试

        //websocket排除
        filterChainDefinitionMap.put("/websocket/**", "anon");//系统通知和公告
        filterChainDefinitionMap.put("/newsWebsocket/**", "anon");//CMS模块
        filterChainDefinitionMap.put("/vxeSocket/**", "anon");//JVxeTable无痕刷新示例
        filterChainDefinitionMap.put("/eoaSocket/**","anon");//我的聊天

        //性能监控  TODO 存在安全漏洞泄露TOEKN（durid连接池也有）
        // filterChainDefinitionMap.put("/actuator/**", "anon");


        //患者端接口
        filterChainDefinitionMap.put("/patient/updateUserInfo", "anon");
        // filterChainDefinitionMap.put("/doctor/**", "anon");
        filterChainDefinitionMap.put("/medicinal/**", "anon");
        filterChainDefinitionMap.put("/imApi/**", "anon");
        filterChainDefinitionMap.put("/wxpay/**", "anon");


        filterChainDefinitionMap.put("/patient/loginByWeixin", "anon");
        filterChainDefinitionMap.put("/patient/login", "anon");
        filterChainDefinitionMap.put("/patient/patientRegister", "anon");
        filterChainDefinitionMap.put("/patient/checkChannelId", "anon");
        filterChainDefinitionMap.put("/doctor/regSendSMS", "anon");
        filterChainDefinitionMap.put("/doctor/updateDoctorPwd", "anon");
        filterChainDefinitionMap.put("/patient/regSendSMS", "anon");
        filterChainDefinitionMap.put("/patient/getOpenIdByWeixinMini", "anon");
        filterChainDefinitionMap.put("/doctor/login", "anon");
        filterChainDefinitionMap.put("/doctor/verifyLogin", "anon");
        filterChainDefinitionMap.put("/doctor/faceCompare", "anon");
        filterChainDefinitionMap.put("/doctor/upload", "anon");
        filterChainDefinitionMap.put("/doctorEnroll/addOrUpdateEndEnroll", "anon");
        filterChainDefinitionMap.put("/doctorEnroll/doctorEndEnrollDetail", "anon");

        // 对外开放接口 lty
        filterChainDefinitionMap.put("/api/**", "anon");
        // 对外开放接口 lty
        filterChainDefinitionMap.put("/openApi/**", "anon");
        // 医生注册 lty
        filterChainDefinitionMap.put("/doctorRegister/**", "anon");
        // 字典查询 lty
        filterChainDefinitionMap.put("/sys/dict/getDictItems/**", "anon");
        // 医生获取微信信息
        filterChainDefinitionMap.put("/doctor/getOpenIdByWeixinMini", "anon");
        // 患者自动登录 lty
        filterChainDefinitionMap.put("/patient/autoLogin", "anon");
        // 医生退出登录 lty
        filterChainDefinitionMap.put("/doctor/loginOut", "anon");
        // 京东物流回调换取token lty
        filterChainDefinitionMap.put("/expressConfig/jdToken", "anon");
        // 轮播图-患者小程序 lty
        filterChainDefinitionMap.put("/attachment/getCarouselList", "anon");
        // 查询推荐科室-患者小程序 lty
        filterChainDefinitionMap.put("/zeroyOrganization/getPopularDepartmentList", "anon");
        // 查询推荐医生-患者小程序 lty
        filterChainDefinitionMap.put("/doctor/getTopDoctorList", "anon");
        filterChainDefinitionMap.put("/doctor/getDoctorDetail", "anon");
        // 医生通知获取问诊列表 qyw
        filterChainDefinitionMap.put("/doctor/getInquries", "anon");
        // 忘记密码修改密码-患者小程序 lty
        filterChainDefinitionMap.put("/patient/updatePatientPwd", "anon");
        // 客户端登录-患者小程序 lty
        filterChainDefinitionMap.put("/patient/loginByWx", "anon");
        // 客户端登录-患者小程序 lty
        filterChainDefinitionMap.put("/patient/loginByApp", "anon");
        // 客户端code换手机号-患者小程序 lty
        filterChainDefinitionMap.put("/patient/getPhoneNumber", "anon");
        // 客户端code换手机号-患者小程序 lty
        filterChainDefinitionMap.put("/patient/getOpenId", "anon");
        // 客户端获取scheme码-患者小程序 lty
        filterChainDefinitionMap.put("/patient/getScheme", "anon");
        // 客户端code换手机号-医生小程序 lty
        filterChainDefinitionMap.put("/doctor/getOpenId", "anon");
        // 客户端查询医院公告-患者小程序 lty
        filterChainDefinitionMap.put("/publish/getPublishList", "anon");
        // 查询仟佰岁未上传图片的药品-H5 lty
        filterChainDefinitionMap.put("/codexQianbs/listImageNotUpload", "anon");
        // 图片上传取消token限制-仟佰岁药品上传无需登录 lty
        filterChainDefinitionMap.put("/common/uploadFile", "anon");
        // 仟佰岁药品图片上传 lty
        filterChainDefinitionMap.put("/codexQianbs/uploadImage", "anon");
        //泰康查询支付接口
        filterChainDefinitionMap.put("/taiKang/pay/getById", "anon");
        //原力对外开放接口
        filterChainDefinitionMap.put("/api/yuanli/**", "anon");

        //小程序对外开放接口
        filterChainDefinitionMap.put("/shop/listShops", "anon");
        filterChainDefinitionMap.put("/addressTmp/add", "anon");
        filterChainDefinitionMap.put("/shop/listTypes", "anon");
        filterChainDefinitionMap.put("/pharmacyChannelConfig/getByChannel/**", "anon");
        filterChainDefinitionMap.put("/shop/listByType", "anon");
        filterChainDefinitionMap.put("/codexQianbsShop/calcPrice", "anon");
        filterChainDefinitionMap.put("/wxpay/shopPaySuccessCallBackbuchang/**", "anon");

        // 添加自己的过滤器并且取名为jwt
        Map<String, Filter> filterMap = new HashMap<String, Filter>(1);
        //如果cloudServer为空 则说明是单体 需要加载跨域配置
        Object cloudServer = env.getProperty(CommonConstant.CLOUD_SERVER_KEY);
        filterMap.put("jwt", new JwtFilter(cloudServer==null));
        shiroFilterFactoryBean.setFilters(filterMap);
        // <!-- 过滤链定义，从上向下顺序执行，一般将/**放在最为下边
        filterChainDefinitionMap.put("/**", "jwt");

        // 未授权界面返回JSON
        shiroFilterFactoryBean.setUnauthorizedUrl("/sys/common/403");
        shiroFilterFactoryBean.setLoginUrl("/sys/common/403");
        shiroFilterFactoryBean.setFilterChainDefinitionMap(filterChainDefinitionMap);
        return shiroFilterFactoryBean;
    }

    @Bean("securityManager")
    public DefaultWebSecurityManager securityManager(ShiroRealm myRealm) {
        DefaultWebSecurityManager securityManager = new DefaultWebSecurityManager();
        securityManager.setRealm(myRealm);

        /*
         * 关闭shiro自带的session，详情见文档
         * http://shiro.apache.org/session-management.html#SessionManagement-
         * StatelessApplications%28Sessionless%29
         */
        DefaultSubjectDAO subjectDAO = new DefaultSubjectDAO();
        DefaultSessionStorageEvaluator defaultSessionStorageEvaluator = new DefaultSessionStorageEvaluator();
        defaultSessionStorageEvaluator.setSessionStorageEnabled(false);
        subjectDAO.setSessionStorageEvaluator(defaultSessionStorageEvaluator);
        securityManager.setSubjectDAO(subjectDAO);
        //自定义缓存实现,使用redis
        securityManager.setCacheManager(redisCacheManager());
        return securityManager;
    }

    /**
     * 下面的代码是添加注解支持
     * @return
     */
    @Bean
    @DependsOn("lifecycleBeanPostProcessor")
    public DefaultAdvisorAutoProxyCreator defaultAdvisorAutoProxyCreator() {
        DefaultAdvisorAutoProxyCreator defaultAdvisorAutoProxyCreator = new DefaultAdvisorAutoProxyCreator();
        defaultAdvisorAutoProxyCreator.setProxyTargetClass(true);
        /**
         * 解决重复代理问题 github#994
         * 添加前缀判断 不匹配 任何Advisor
         */
        defaultAdvisorAutoProxyCreator.setUsePrefix(true);
        defaultAdvisorAutoProxyCreator.setAdvisorBeanNamePrefix("_no_advisor");
        return defaultAdvisorAutoProxyCreator;
    }

    @Bean
    public static LifecycleBeanPostProcessor lifecycleBeanPostProcessor() {
        return new LifecycleBeanPostProcessor();
    }

    @Bean
    public AuthorizationAttributeSourceAdvisor authorizationAttributeSourceAdvisor(DefaultWebSecurityManager securityManager) {
        AuthorizationAttributeSourceAdvisor advisor = new AuthorizationAttributeSourceAdvisor();
        advisor.setSecurityManager(securityManager);
        return advisor;
    }

    /**
     * cacheManager 缓存 redis实现
     * 使用的是shiro-redis开源插件
     *
     * @return
     */
    public RedisCacheManager redisCacheManager() {
        log.info("===============(1)创建缓存管理器RedisCacheManager");
        RedisCacheManager redisCacheManager = new RedisCacheManager();
        redisCacheManager.setRedisManager(redisManager());
        //redis中针对不同用户缓存(此处的id需要对应user实体中的id字段,用于唯一标识)
        redisCacheManager.setPrincipalIdFieldName("id");
        //用户权限信息缓存时间
        redisCacheManager.setExpire(200000);
        return redisCacheManager;
    }

    /**
     * 配置shiro redisManager
     * 使用的是shiro-redis开源插件
     *
     * @return
     */
    @Bean
    public IRedisManager redisManager() {
        log.info("===============(2)创建RedisManager,连接Redis..");
        IRedisManager manager;
        // redis 单机支持，在集群为空，或者集群无机器时候使用 add by jzyadmin@163.com
        if (lettuceConnectionFactory.getClusterConfiguration() == null || lettuceConnectionFactory.getClusterConfiguration().getClusterNodes().isEmpty()) {
            RedisManager redisManager = new RedisManager();
            redisManager.setHost(lettuceConnectionFactory.getHostName());
            redisManager.setPort(lettuceConnectionFactory.getPort());
            redisManager.setDatabase(lettuceConnectionFactory.getDatabase());
            redisManager.setTimeout(0);
            if (!StringUtils.isEmpty(lettuceConnectionFactory.getPassword())) {
                redisManager.setPassword(lettuceConnectionFactory.getPassword());
            }
            manager = redisManager;
        }else{
            // redis集群支持，优先使用集群配置
            RedisClusterManager redisManager = new RedisClusterManager();
            Set<HostAndPort> portSet = new HashSet<>();
            lettuceConnectionFactory.getClusterConfiguration().getClusterNodes().forEach(node -> portSet.add(new HostAndPort(node.getHost() , node.getPort())));
            JedisCluster jedisCluster = new JedisCluster(portSet);
            redisManager.setJedisCluster(jedisCluster);
            manager = redisManager;
        }
        return manager;
    }

}
