package com.zeroy.huamei.hospital.zeroyDoctor.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.DoctorExportXls;
import com.zeroy.huamei.hospital.zeroyDoctor.service.DoctorExportXlsService;
import com.zeroy.huamei.hospital.zeroyDoctor.vo.DoctorExportXlsVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.concurrent.CompletableFuture;


@Api(tags = "医生数据导入")
@RestController
@RequestMapping("/doctorExportXls")
@Slf4j
public class DoctorExportXlsController extends JeecgController<DoctorExportXls, DoctorExportXlsService> {


    @Autowired
    private DoctorExportXlsService doctorExportXlsService;


    /**
     * 分页列表查询 导入时间、导入量、推送量、完成量、导出
     *
     * @param view
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "分页列表查询")
    @ApiOperation(value="分页列表查询", notes="分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(DoctorExportXls view,
                                   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                                   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
                                   HttpServletRequest req) {
        Page<DoctorExportXlsVO> pageHelper = new Page<>(pageNo, pageSize);
        IPage<DoctorExportXlsVO> pageList =doctorExportXlsService.doctorExportXlsList(pageHelper);
        return Result.OK(pageList);
    }


    //立即触发
    @PostMapping(value = "/triggerEnroll")
    public Result<?> triggerEnroll(@RequestBody DoctorExportXls doctorExportXls) {
        LambdaQueryWrapper<DoctorExportXls> query = new LambdaQueryWrapper<>();
        query.eq(DoctorExportXls::getDiagId,doctorExportXls.getDiagId());
        query.eq(DoctorExportXls::getSendStatue,"0");
        List<DoctorExportXls> pageList = doctorExportXlsService.list(query);
        if(pageList.size() == 0){
            return Result.error("勿重复触发");
        }
        LambdaUpdateWrapper<DoctorExportXls> wrapper = new LambdaUpdateWrapper<DoctorExportXls>()
                .eq(DoctorExportXls::getDiagId, doctorExportXls.getDiagId())
                .set(DoctorExportXls::getSendStatue,"1");
        doctorExportXlsService.update(wrapper);
        CompletableFuture.supplyAsync(() -> {
            doctorExportXlsService.triggerEnroll(pageList);
            return null;
        });
        return Result.OK("操作成功！");
    }

    /**
     * 导出excel
     *
     * @param request
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, DoctorExportXls doctorExportXls) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        LambdaQueryWrapper<DoctorExportXls> query = new LambdaQueryWrapper<>();
        query.eq(DoctorExportXls::getDiagId,doctorExportXls.getDiagId());
        List<DoctorExportXls> pageList = doctorExportXlsService.list(query);
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "医生导入数据");
        mv.addObject(NormalExcelConstants.CLASS, DoctorExportXls.class);
        ExportParams exportParams = new ExportParams("医生导入数据报表", "导出人:" + sysUser.getRealname(),"医生导入数据");
        mv.addObject(NormalExcelConstants.PARAMS, exportParams);
        mv.addObject(NormalExcelConstants.DATA_LIST, pageList);
        return mv;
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
        return super.importExcel(request, response, DoctorExportXls.class);
    }

}
