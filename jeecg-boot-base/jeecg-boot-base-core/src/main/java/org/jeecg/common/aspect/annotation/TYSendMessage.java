package org.jeecg.common.aspect.annotation;

import java.lang.annotation.*;

/**
 * JDSendMessage请求拦截专用注解
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
@Documented
public @interface TYSendMessage {

    String type() default "";

}
