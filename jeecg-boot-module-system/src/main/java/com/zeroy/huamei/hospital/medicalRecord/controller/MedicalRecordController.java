package com.zeroy.huamei.hospital.medicalRecord.controller;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.medicalRecord.dto.JdDataOverviewDTO;
import com.zeroy.huamei.hospital.medicalRecord.entity.MedicalRecord;
import com.zeroy.huamei.hospital.medicalRecord.query.MedicalRecordQuery;
import com.zeroy.huamei.hospital.medicalRecord.req.MedicalDoctorReq;
import com.zeroy.huamei.hospital.medicalRecord.req.MedicalQueryReq;
import com.zeroy.huamei.hospital.medicalRecord.service.IMedicalRecordService;
import com.zeroy.huamei.hospital.medicalRecord.vo.MedicalRecordDoctorVO;
import com.zeroy.huamei.hospital.medicalRecord.vo.MedicalRecordListAllVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.text.ParseException;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @Description: 门诊病例
 * @Author: zeroy-cloud
 * @Date: 2021-07-15
 * @Version: V1.0
 */
@Api(tags = "门诊病例")
@RestController
@RequestMapping("/patientmedicalrcords/patientmedicalrcords")
@Slf4j
@RequiredArgsConstructor
public class MedicalRecordController extends JeecgController<MedicalRecord, IMedicalRecordService> {

    private final IMedicalRecordService patientMedicalRecordService;

    /**
     * 分页列表查询
     *
     * @param patientMedicalRecord
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "门诊病例-分页列表查询")
    @ApiOperation(value = "门诊病例-分页列表查询", notes = "门诊病例-分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(MedicalRecord patientMedicalRecord, @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo, @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize, HttpServletRequest req) {
//        QueryWrapper<MedicalRecord> queryWrapper = QueryGenerator.initQueryWrapper(patientMedicalRecord, req.getParameterMap());
        QueryWrapper<MedicalRecord> queryWrapper = new QueryWrapper<>();

        if (queryWrapper.getExpression().getOrderBy().size() > 0) {
            queryWrapper.getExpression().getOrderBy().remove(0);
        }

        Page<MedicalRecord> page = new Page<MedicalRecord>(pageNo, pageSize);
        IPage<MedicalRecord> pageList = patientMedicalRecordService.newPage(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 京东分页列表查询
     *
     * @param medicalQueryReq
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "京东门诊病例-分页列表查询")
    @ApiOperation(value = "京东门诊病例-分页列表查询", notes = "京东门诊病例-分页列表查询")
    @GetMapping(value = "/jdList")
    public Result<?> jdList(MedicalQueryReq medicalQueryReq, @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize, HttpServletRequest req) {
        MedicalRecordQuery query = new MedicalRecordQuery();
        BeanUtil.copyProperties(medicalQueryReq, query);
        IPage<MedicalRecordListAllVO> pageList = null;
        try {
            pageList = patientMedicalRecordService.jdListAll(query, pageNo,pageSize);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return Result.OK(pageList);
    }

    /**
     * 京东数据概览
     *
     * @param medicalQueryReq
     * @return
     */
    @AutoLog(value = "京东门诊病例-数据概览")
    @ApiOperation(value = "京东门诊病例-数据概览", notes = "京东门诊病例-数据概览")
    @GetMapping(value = "/jdDataOverview")
    public Result<?> jdDataOverview(MedicalQueryReq medicalQueryReq) {
        JdDataOverviewDTO dto = null;
        try {
            dto = patientMedicalRecordService.jdDataOverview(medicalQueryReq);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return Result.OK(dto);
    }
    /**
     * 京东数据图表数据
     *
     * @param type
     * @return
     */
    @AutoLog(value = "京东门诊病例-图表数据")
    @ApiOperation(value = "京东门诊病例-图表数据", notes = "京东门诊病例-图表数据")
    @GetMapping(value = "/jdDataChart")
    public Result<?> jdDataChart(Integer type) {
        Map<String, Object> maps = patientMedicalRecordService.jdDataChart(type);
        return Result.OK(maps);
    }


    /**
     * 京东导出excel
     *
     * @param medicalQueryReq
     * @param pageNo
     * @param pageSize
     * @param req
     */
    @RequestMapping(value = "/jdExportXls")
    public ModelAndView jdExportXls(MedicalQueryReq medicalQueryReq, @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                  @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize, HttpServletRequest req) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        MedicalRecordQuery query = new MedicalRecordQuery();
        BeanUtil.copyProperties(medicalQueryReq, query);
        List<MedicalRecordListAllVO> pageList = null;
        try {
            pageList = patientMedicalRecordService.jdListAllExport(query);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "京东病历");
        mv.addObject(NormalExcelConstants.CLASS, MedicalRecordListAllVO.class);
        ExportParams exportParams = new ExportParams("京东病历报表", "导出人:" + sysUser.getRealname(),"京东病历");
        mv.addObject(NormalExcelConstants.PARAMS, exportParams);
        mv.addObject(NormalExcelConstants.DATA_LIST, pageList);
        return mv;
    }


    @GetMapping(value = "/doctorlist")
    public Result<?> queryPageByDoctorList(MedicalRecord patientmedicalrcords, @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo, @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize, HttpServletRequest req) {
//        QueryWrapper<MedicalRecord> queryWrapper = QueryGenerator.initQueryWrapper(patientmedicalrcords, req.getParameterMap());
        QueryWrapper<MedicalRecord> queryWrapper = new QueryWrapper<>();
        String[] idCardNos = req.getParameterValues("idCardNo");
        if (null != idCardNos && idCardNos.length > 0) {
            queryWrapper.eq("C.IDCARDNO", idCardNos[0]);
        } else {
            return Result.error("参数错误");
        }

        if (queryWrapper.getExpression().getOrderBy().size() > 0)
            queryWrapper.getExpression().getOrderBy().remove(0); //去掉createtime排序

        Page<MedicalRecord> page = new Page<MedicalRecord>(pageNo, pageSize);
        IPage<MedicalRecord> pageList = patientMedicalRecordService.newPage(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 添加
     *
     * @param patientmedicalrcords
     * @return
     */
    @AutoLog(value = "门诊病例-添加")
    @ApiOperation(value = "门诊病例-添加", notes = "门诊病例-添加")
    @PostMapping(value = "/add")
    public Result<?> add(@RequestBody MedicalRecord patientmedicalrcords) {
        patientmedicalrcords.setTreatmentTime(new Date());
        patientMedicalRecordService.save(patientmedicalrcords);
        return Result.OK("添加成功！");
    }


    @GetMapping(value = "/jdDoctorData")
    public Result<?> jdDoctorData(MedicalDoctorReq req,
                                  @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                  @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) throws ParseException {
        return Result.OK(patientMedicalRecordService.jdDoctorData(req,pageNo,pageSize));
    }


    @RequestMapping(value = "/jdDoctorExportXls")
    public ModelAndView jdExportXls(MedicalDoctorReq doctorReq, @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                    @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        List<MedicalRecordDoctorVO> pageList = null;
        try {
            pageList = patientMedicalRecordService.jdDoctorDataExport(doctorReq,pageNo,pageSize);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "京东人员统计报表");
        mv.addObject(NormalExcelConstants.CLASS, MedicalRecordDoctorVO.class);
        ExportParams exportParams = new ExportParams("京东人员统计报表", "导出人:" + sysUser.getRealname(),"京东人员统计报表");
        mv.addObject(NormalExcelConstants.PARAMS, exportParams);
        mv.addObject(NormalExcelConstants.DATA_LIST, pageList);
        return mv;
    }


    /**
     * 编辑
     *
     * @param patientmedicalrcords
     * @return
     */
    @AutoLog(value = "门诊病例-编辑")
    @ApiOperation(value = "门诊病例-编辑", notes = "门诊病例-编辑")
    @PutMapping(value = "/edit")
    public Result<?> edit(@RequestBody MedicalRecord patientmedicalrcords) {
        patientMedicalRecordService.updateById(patientmedicalrcords);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "门诊病例-通过id删除")
    @ApiOperation(value = "门诊病例-通过id删除", notes = "门诊病例-通过id删除")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam(name = "id", required = true) String id) {
        patientMedicalRecordService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "门诊病例-批量删除")
    @ApiOperation(value = "门诊病例-批量删除", notes = "门诊病例-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    public Result<?> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.patientMedicalRecordService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "门诊病例-通过id查询")
    @ApiOperation(value = "门诊病例-通过id查询", notes = "门诊病例-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id", required = true) String id) {
        MedicalRecord patientmedicalrcords = patientMedicalRecordService.getById(id);
        if (patientmedicalrcords == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(patientmedicalrcords);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param patientmedicalrcords
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, MedicalRecord patientmedicalrcords) {
        return super.exportXls(request, patientmedicalrcords, MedicalRecord.class, "门诊病例");
    }

    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, MedicalRecord.class);
    }


}
