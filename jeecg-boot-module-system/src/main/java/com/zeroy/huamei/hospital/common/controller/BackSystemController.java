package com.zeroy.huamei.hospital.common.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.common.service.QuoteInterrogationService;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import com.zeroy.huamei.hospital.prescription.query.PrescriptionQuery;
import com.zeroy.huamei.hospital.prescription.service.IPrescriptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

/**
 * 后台问诊相关处理方法
 *
 * @author Zeroy
 */
@RestController
@RequestMapping("/interrogation")
@Slf4j
@RequiredArgsConstructor
public class BackSystemController {

    private final QuoteInterrogationService service;
    private final IPrescriptionService prescriptionService;

    /**
     * 获取病例
     *
     * @param req
     * @return
     */
    @GetMapping(value = "/getCaseList")
    public Result<?> getCaseList(HttpServletRequest req) {
        return service.getCaseList(req);
    }


    /**
     * 获取发药订单列表
     */
    @GetMapping(value = "/getOrderList")
    public Result<?> getCaseList(PrescriptionQuery query,
                                 @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                 @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Page<Prescription> page = new Page<>(pageNo, pageSize);
        IPage<Prescription> pageList = prescriptionService.getCaseList(page, query);
        return Result.OK(pageList);
    }
}
