package com.zeroy.huamei.hospital.swkExpressDetail.controller;

import com.zeroy.huamei.hospital.swkExpressDetail.dto.ShopDTO;
import com.zeroy.huamei.hospital.swkExpressDetail.service.SwkExpressDetailService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.springframework.web.bind.annotation.*;

@Api(tags="数维康物流信息")
@RestController
@RequestMapping("/swkExpressDetail")
@RequiredArgsConstructor
@Slf4j
public class SwkExpressDetailController {

    private final SwkExpressDetailService swkExpressDetailService;

    @AutoLog(value = "数维康物流信息修改")
    @ApiOperation(value = "数维康物流信息修改", notes = "数维康物流信息修改")
    @PostMapping(value = "/swkLogisticsUpdate")
    public Result<?> swkLogisticsUpdate(@RequestBody ShopDTO dto){
        Result<?> result =  swkExpressDetailService.swkLogisticsUpdate(dto);
        return Result.OK(result);
    }
}
