package com.zeroy.huamei.hospital.report.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.common.CommonConfig;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationService;
import com.zeroy.huamei.hospital.report.dto.PrescriptionReimbursementDTO;
import com.zeroy.huamei.hospital.report.entity.QuoEntity;
import com.zeroy.huamei.hospital.report.entity.QuoExportQuoXlsEntity;
import com.zeroy.huamei.hospital.report.entity.QuoListEntity;
import com.zeroy.huamei.hospital.report.service.IHospitalReportService;
import com.zeroy.huamei.hospital.zeroyUserinfo.bo.ZeroyUserinfoBO;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;

/**
 * 报表及首页统计
 *
 * @author Zeroy
 */
@RestController
@RequestMapping("/report")
@RequiredArgsConstructor
@Slf4j
public class HospitalReportController extends JeecgController<QuoEntity, IHospitalReportService> {

    private final IHospitalReportService reportService;
    private final IZeroyUserinfoService zeroyUserinfoService;
    private final IQuoteInterrogationService quoteInterrogationService;

    //问诊明细查询
    @GetMapping(value = "/queryQuoList")
    public Result<?> queryPageList(QuoEntity quoEntity,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) throws Exception {
        ZeroyUserinfoBO user = zeroyUserinfoService.getUserInfoBySystemId();
        quoEntity.setHospitalId(user.getInstitutionId());
        Page<QuoEntity> page = new Page<>(pageNo, pageSize);
        IPage<QuoEntity> pageList = reportService.newPage(page, quoEntity);
        return Result.OK(pageList);
    }

    /**
     * 问诊明细导出
     *
     * @param quoEntity
     * @return
     */
    @RequestMapping(value = "/exportQuoXls")
    public ModelAndView exportQuoXls(QuoEntity quoEntity) throws Exception {
        ZeroyUserinfoBO user = zeroyUserinfoService.getUserInfoBySystemId();
        quoEntity.setHospitalId(user.getInstitutionId());
        Page<QuoEntity> page = new Page<>(1, 1000000);
        IPage<QuoEntity> pageList = reportService.newPage(page, quoEntity);
        List<QuoEntity> quoEntities = pageList.getRecords();
        List<QuoExportQuoXlsEntity> quoExportQuoXlsEntity = new ArrayList<>();
        for (QuoEntity quoEntity1 : quoEntities) {
            QuoExportQuoXlsEntity quoExportQuoXlsEntity1 = new QuoExportQuoXlsEntity();
            BeanUtils.copyProperties(quoEntity1, quoExportQuoXlsEntity1);
            quoExportQuoXlsEntity.add(quoExportQuoXlsEntity1);
        }
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "问诊明细");
        mv.addObject(NormalExcelConstants.CLASS, QuoExportQuoXlsEntity.class);
        mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("问诊明细报表", "导出人:" + user.getUserName(), "问诊明细"));
        mv.addObject(NormalExcelConstants.DATA_LIST, quoExportQuoXlsEntity);
        return mv;
    }

    //科室问诊汇总
    @GetMapping(value = "/queryQuoTotalList")
    public Result<?> queryQuoTotalList(QuoListEntity ipReservation, @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo, @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize, HttpServletRequest req) {
        try {
            ZeroyUserinfoBO user = zeroyUserinfoService.getUserInfoBySystemId();

            QuoListEntity quoListEntity = new QuoListEntity();

            String[] beginTime = req.getParameterValues("beginTime");
            String[] endTime = req.getParameterValues("endTime");
            if (null != beginTime && beginTime.length > 0) {
                quoListEntity.setBeginTime(beginTime[0] + " 00:00:00");
            }
            if (null != beginTime && beginTime.length > 0) {
                quoListEntity.setEndTime(endTime[0] + " 23:59:59");
            }

            if (!CommonConfig.SYSTEM_ADMIN.equals(user.getId())) {
                quoListEntity.setHospitalId(user.getInstitutionId());//控制只能查询自己医院的数据，超级管理员除外
            }

            List<QuoListEntity> pageList = reportService.departTotalPage(quoListEntity);
            return Result.OK(pageList);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Result.error("查询异常");
    }

    //科室医生问诊汇总
    @GetMapping(value = "/queryQuoDoctorTotalList")
    public Result<?> queryQuoDoctorTotalList(QuoListEntity ipReservation, @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo, @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize, HttpServletRequest req) {
        try {
            ZeroyUserinfoBO user = zeroyUserinfoService.getUserInfoBySystemId();

            QuoListEntity quoListEntity = new QuoListEntity();

            String[] beginTime = req.getParameterValues("beginTime");
            String[] endTime = req.getParameterValues("endTime");
            if (null != beginTime && beginTime.length > 0) {
                quoListEntity.setBeginTime(beginTime[0] + " 00:00:00");
            }
            if (null != beginTime && beginTime.length > 0) {
                quoListEntity.setEndTime(endTime[0] + " 23:59:59");
            }

            if (!CommonConfig.SYSTEM_ADMIN.equals(user.getId())) {
                quoListEntity.setHospitalId(user.getInstitutionId());//控制只能查询自己医院的数据，超级管理员除外
            }

            List<QuoListEntity> pageList = reportService.departDoctorTotalPage(quoListEntity);
            return Result.OK(pageList);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Result.error("查询异常");
    }


    //问诊总数
    @GetMapping(value = "/getQuoAll")
    public Result<?> getQuoAll() {
        return Result.OK(reportService.getQuoAll());
    }

    //西药处方总数
    @GetMapping(value = "/getQuoWestScriptAll")
    public Result<?> getQuoWestScriptAll() {
        return Result.OK(reportService.getQuoWestScriptAll());
    }

    //在线问诊总数
    @GetMapping(value = "/getQuoOnlineAll")
    public Result<?> getQuoOnlineAll() {
        return Result.OK(reportService.getQuoOnlineAll());
    }

    /**
     * 报销配置
     */
    @AutoLog(value = "报销配置")
    @ApiOperation(value = "报销配置", notes = "报销配置")
    @PostMapping(value = "/reimbursement")
    public Result<?> reimbursement(@RequestBody PrescriptionReimbursementDTO dto) throws Exception {
        quoteInterrogationService.reimbursement(dto);
        return Result.OK();
    }

}
