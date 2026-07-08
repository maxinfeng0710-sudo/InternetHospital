package com.zeroy.huamei.hospital.quoteinterrogation.controller;

import com.zeroy.huamei.hospital.quoteinterrogation.service.IAnswerInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Api(tags = "一问一答")
@RestController
@RequestMapping("/answer")
@Slf4j
@RequiredArgsConstructor
public class AnswerInfoController {

    private final IAnswerInfoService answerInfoService;

    @AutoLog(value = "患者端-一问一答")
    @ApiOperation(value = "健康咨询-一问一答", notes = "健康咨询-一问一答")
    @GetMapping(value = "/getQuestions")
    public Result<?> getQuestions(@RequestParam(name = "hospitalId") Long hospitalId,
                                  @RequestParam(name = "page", defaultValue = "1") Integer page) {
        return Result.OK(answerInfoService.getQuestions(hospitalId, page));
    }

}
