package com.zeroy.huamei.hospital.taiKangPayOrder.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zeroy.huamei.hospital.taiKangPayOrder.entity.TaiKangPayOrder;
import com.zeroy.huamei.hospital.taiKangPayOrder.service.TaiKangPayService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author MXF
 * @date 2025/1/13
 */
@Api(tags = "泰康支付")
@RestController
@RequestMapping("/taiKang/pay")
@Slf4j
public class TaiKangPayOrderController extends JeecgController<TaiKangPayOrder, TaiKangPayService> {


    @Autowired
    private TaiKangPayService taiKangPayService;

    @AutoLog(value = "泰康支付查询")
    @ApiOperation(value = "泰康支付查询", notes = "泰康支付查询")
    @GetMapping(value = "/getById")
    public Result<?> queryPageList(@RequestParam String orderId) {
        LambdaQueryWrapper<TaiKangPayOrder> lambdaQueryWrapper = new LambdaQueryWrapper<TaiKangPayOrder>();
        lambdaQueryWrapper.eq(TaiKangPayOrder::getTaiKangOrder, orderId);
        lambdaQueryWrapper.orderByDesc(TaiKangPayOrder::getCreateTime);
        List<TaiKangPayOrder> list = taiKangPayService.list(lambdaQueryWrapper);
        if (list.size() == 0){
            return Result.OK();
        }
        log.info("list:,{}",list.get(0));
        return Result.OK(list.get(0));
    }

}
