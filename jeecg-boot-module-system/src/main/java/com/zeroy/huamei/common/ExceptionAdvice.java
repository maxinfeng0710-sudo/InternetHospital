package com.zeroy.huamei.common;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.CommonConstant;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import javax.validation.ValidationException;
import java.util.Objects;

/**
 * 全局异常处理
 *
 * @author: lty
 */
@ControllerAdvice(annotations = {Controller.class, RestController.class})
@Slf4j
@AllArgsConstructor
public class ExceptionAdvice {

    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public Result<?> handleMissingParamException(BindException exception) {
        log.error("参数校验异常：", exception);
        return Result.error(
                Objects.requireNonNull(exception.getBindingResult().getFieldError()).getDefaultMessage(),
                CommonConstant.SC_INTERNAL_CLIENT_ERROR_400
        );
    }

    @ExceptionHandler(ValidationException.class)
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public Result<?> handleMissingParamException(ValidationException exception) {
        return Result.error(exception.getMessage());
    }


    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public Result<?> handleMissingParamException(MethodArgumentTypeMismatchException exception) {
        log.error("controller异常：", exception);
        return Result.error("系统开小差了，请重试");
    }

    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<?> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        log.error(e.getMessage(), e);
        return Result.error(e.getBindingResult().getAllErrors().get(0).getDefaultMessage());
    }


    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.OK)
    @ResponseBody
    public Result<?> handleMissingParamException(Exception exception) {
        log.error("controller异常：", exception);
        return Result.error(exception.getMessage());
    }

}
