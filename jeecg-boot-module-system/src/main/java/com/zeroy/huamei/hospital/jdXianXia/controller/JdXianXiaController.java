package com.zeroy.huamei.hospital.jdXianXia.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.jdXianXia.entity.JdXianXia;
import com.zeroy.huamei.hospital.jdXianXia.service.JdXianXiaService;
import com.zeroy.huamei.hospital.jdXianXia.vo.JdXianXiaVO;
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


@Api(tags = "京东线下数据")
@RestController
@RequestMapping("/jdxianxia")
@Slf4j
public class JdXianXiaController extends JeecgController<JdXianXia, JdXianXiaService> {


    @Autowired
    private JdXianXiaService jdXianXiaService;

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
    public Result<?> queryPageList(JdXianXia view,
                                   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                                   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
                                   HttpServletRequest req) {
        Page<JdXianXiaVO> pageHelper = new Page<>(pageNo, pageSize);
        IPage<JdXianXiaVO> pageList =jdXianXiaService.jdXianXiaVOList(pageHelper);
        return Result.OK(pageList);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param jdXianXia
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, JdXianXia jdXianXia) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        List<JdXianXia> pageList = jdXianXiaService.jdXianXias(jdXianXia.getDiagId());
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "京东线下数据");
        mv.addObject(NormalExcelConstants.CLASS, JdXianXia.class);
        ExportParams exportParams = new ExportParams("京东病历报表", "导出人:" + sysUser.getRealname(),"京东线下数据");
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
        return super.importExcel(request, response, JdXianXia.class);
    }

}
