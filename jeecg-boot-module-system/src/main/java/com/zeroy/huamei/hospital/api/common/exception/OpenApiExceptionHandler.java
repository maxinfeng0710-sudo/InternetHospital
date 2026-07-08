package com.zeroy.huamei.hospital.api.common.exception;

import com.zeroy.huamei.hospital.api.common.dto.OpenApiResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 异常处理器
 * 
 * @Author scott
 * @Date 2019
 */
@RestControllerAdvice
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
public class OpenApiExceptionHandler {

	/**
	 * 处理自定义异常
	 */
	@ExceptionHandler(OpenApiException.class)
	@ResponseStatus(HttpStatus.OK)
	@ResponseBody
	public OpenApiResult handleOAException(OpenApiException e){
		log.error(e.getMessage(), e);
		return OpenApiResult.fail(e.getCode());
	}

}
