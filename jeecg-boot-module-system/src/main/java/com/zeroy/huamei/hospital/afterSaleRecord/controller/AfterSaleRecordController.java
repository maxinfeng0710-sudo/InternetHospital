package com.zeroy.huamei.hospital.afterSaleRecord.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.zeroy.huamei.hospital.afterSaleRecord.entity.AfterSaleRecord;
import com.zeroy.huamei.hospital.afterSaleRecord.service.AfterSaleRecordServiceImpl;
import com.zeroy.huamei.hospital.patient.dto.RefundDTO;
import com.zeroy.huamei.hospital.patient.service.WeChatPayService;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.util.RedisUtil;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 售后记录信息
 * @author Zeroy
 *
 */
@RestController
@RequestMapping("/afterSaleRecord")
@RequiredArgsConstructor
@Slf4j
public class AfterSaleRecordController  extends JeecgController<AfterSaleRecord, AfterSaleRecordServiceImpl> {

    private final AfterSaleRecordServiceImpl afterSaleRecordService;

    private final WeChatPayService payService;

    private final RedisUtil redisUtil;

    /**
     * 分页列表查询
     */
    @AutoLog(value = "售后记录信息-分页列表查询")
    @ApiOperation(value = "售后记录信息-分页列表查询", notes = "售后记录信息-分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(AfterSaleRecord afterSaleRecord) {
        QueryWrapper<AfterSaleRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("business_id",afterSaleRecord.getId());
        List<AfterSaleRecord> pageList = afterSaleRecordService.list(queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 管理员 + 用户 申请退款
     */
    @PostMapping("/onlineRefund/{type}")
    public Result<?> onlineRefund(@PathVariable("type") String type,
                                  @RequestBody RefundDTO dto) {
        log.info("微信支付退款请求:{},{}", type, dto.getId());
        String redisKey = "onlineRefund：" + dto.getId();
        if (!redisUtil.getLock(redisKey, 20)) {
            return Result.error("退款申请中，请稍后再试！");
        }
        return payService.onlineRefund(dto, type);
    }
}
