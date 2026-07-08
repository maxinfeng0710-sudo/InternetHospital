package com.zeroy.huamei.hospital.ophthalmicReport.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.ophthalmicReport.entity.OphthalmicReport;
import com.zeroy.huamei.hospital.ophthalmicReport.service.OphthalmicReportService;
import com.zeroy.huamei.hospital.publish.entity.Publish;
import com.zeroy.huamei.hospital.zeroyUserinfo.bo.ZeroyUserinfoBO;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.query.QueryGenerator;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

/**
 * @author MXF
 * @date 2024/7/8
 */
@RestController
@RequestMapping("/ophthalmicReport")
@Slf4j
@RequiredArgsConstructor
public class OphthalmicReportController {
    private final OphthalmicReportService ophthalmicReportService;

    /**
     * 眼科报告分页展示
     *
     * @param ophthalmicReport
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "眼科报告-分页列表查询")
    @ApiOperation(value="眼科报告-分页列表查询", notes="眼科报告-分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> list(OphthalmicReport ophthalmicReport,
                          @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                          @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
                          HttpServletRequest req){
        QueryWrapper<OphthalmicReport> queryWrapper = QueryGenerator.initQueryWrapper(ophthalmicReport, req.getParameterMap());
        if (ophthalmicReport.getOpeningDateBegin() != null){
            queryWrapper.ge("report_time",ophthalmicReport.getOpeningDateBegin());
        }
        if (ophthalmicReport.getOpeningDateEnd() != null){
            queryWrapper.le("report_time",ophthalmicReport.getOpeningDateEnd());
        }
        queryWrapper.orderByDesc("report_time");


        Page<OphthalmicReport> page = new Page<>(pageNo, pageSize);
        IPage<OphthalmicReport> pageList = ophthalmicReportService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

}
