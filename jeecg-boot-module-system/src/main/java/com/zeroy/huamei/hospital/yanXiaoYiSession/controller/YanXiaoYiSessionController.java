package com.zeroy.huamei.hospital.yanXiaoYiSession.controller;

import com.zeroy.huamei.hospital.yanXiaoYiSession.service.YanXiaoYiSessionService;
import io.swagger.annotations.Api;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.util.JwtUtil;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

/**
 * @author MXF
 * @date 2024/7/30
 */
@Api(tags = "眼小医api传输记录")
@RestController
@RequestMapping("/yanxiaoyi/session")
@Slf4j
@RequiredArgsConstructor
public class YanXiaoYiSessionController {

    public final YanXiaoYiSessionService yanXiaoYiSessionService;


    @GetMapping("/findSessionById")
    public Result<?> findSessionById(@RequestParam String sessionId, HttpServletRequest req) {
        String phone = JwtUtil.getUserNameByToken(req);
        return yanXiaoYiSessionService.findById(sessionId, phone);
    }

    @GetMapping("/findPatientSessionById")
    public Result<?> findPatientSessionById(@RequestParam String sessionId){
        return Result.OK(yanXiaoYiSessionService.getById(sessionId));
    }

    @GetMapping("/getReportUrl")
    public Result<?> getReportUrl(@RequestParam String sessionId) throws IOException {
        return yanXiaoYiSessionService.getReportUrl(sessionId);
    }
}
