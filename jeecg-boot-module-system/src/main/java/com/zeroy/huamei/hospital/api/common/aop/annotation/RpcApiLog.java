package com.zeroy.huamei.hospital.api.common.aop.annotation;

import java.lang.annotation.*;

/**
 * 远程调用日志
 *
 * @Target({METHOD,TYPE}) 表示这个注解可以用在类/接口上，还可以用在方法上
 * @Retention(RetentionPolicy.RUNTIME) 表示这是一个运行时注解，即运行起来之后，才获取注解中的相关信息，而不像基本注解如@Override 那种不用运行，在编译时ide就可以进行相关工作的编译时注解。
 * @Documented 表示当执行javadoc的时候，本注解会生成相关文档
 * @author qyw
 */
@Target({ElementType.METHOD,ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RpcApiLog {
    String value() default "";
}
