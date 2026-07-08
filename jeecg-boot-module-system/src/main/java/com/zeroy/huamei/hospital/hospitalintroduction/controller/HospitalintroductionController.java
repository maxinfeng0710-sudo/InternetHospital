package com.zeroy.huamei.hospital.hospitalintroduction.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.hospitalintroduction.entity.Hospitalintroduction;
import com.zeroy.huamei.hospital.hospitalintroduction.service.IHospitalintroductionService;
import com.zeroy.huamei.hospital.zeroyUserinfo.bo.ZeroyUserinfoBO;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;

/**
 * @Description: 医院简介
 * @Author: zeroy-cloud
 * @Date: 2021-07-13
 * @Version: V1.0
 */
@Api(tags = "医院简介")
@RestController
@RequestMapping("/hospitalintroduction")
@Slf4j
public class HospitalintroductionController extends JeecgController<Hospitalintroduction, IHospitalintroductionService> {
    @Autowired
    private IHospitalintroductionService hospitalintroductionService;
    @Autowired
    private IZeroyUserinfoService zeroyUserinfoService;

    /**
     * 分页列表查询
     *
     * @param hospitalintroduction
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "医院简介-分页列表查询")
    @ApiOperation(value = "医院简介-分页列表查询", notes = "医院简介-分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(Hospitalintroduction hospitalintroduction, @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo, @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize, HttpServletRequest req) {
//        QueryWrapper<Hospitalintroduction> queryWrapper = QueryGenerator.initQueryWrapper(hospitalintroduction, req.getParameterMap());
        QueryWrapper<Hospitalintroduction> queryWrapper = new QueryWrapper<>();
        try {
            ZeroyUserinfoBO user = zeroyUserinfoService.getUserInfoBySystemId();
            if (!user.checkSystemAdmin()) {
                queryWrapper.eq("hospital_id", user.getInstitutionId());
            }
        } catch (Exception e) {
            log.error(e.getMessage());
            return Result.error("查询异常");
        }
        Page<Hospitalintroduction> page = new Page<>(pageNo, pageSize);
        IPage<Hospitalintroduction> pageList = hospitalintroductionService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 添加
     *
     * @param hospitalintroduction
     * @return
     */
    @AutoLog(value = "医院简介-添加")
    @ApiOperation(value = "医院简介-添加", notes = "医院简介-添加")
    @PostMapping(value = "/add")
    public Result<?> add(@RequestBody Hospitalintroduction hospitalintroduction) {

        hospitalintroductionService.save(hospitalintroduction);
        return Result.OK("添加成功！");
    }

    /**
     * 编辑
     *
     * @param hospitalintroduction
     * @return
     */
    @AutoLog(value = "医院简介-编辑")
    @ApiOperation(value = "医院简介-编辑", notes = "医院简介-编辑")
    @PutMapping(value = "/edit")
    public Result<?> edit(@RequestBody Hospitalintroduction hospitalintroduction) {
        hospitalintroductionService.updateById(hospitalintroduction);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "医院简介-通过id删除")
    @ApiOperation(value = "医院简介-通过id删除", notes = "医院简介-通过id删除")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam(name = "id") String id) {
        hospitalintroductionService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "医院简介-批量删除")
    @ApiOperation(value = "医院简介-批量删除", notes = "医院简介-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    public Result<?> deleteBatch(@RequestParam(name = "ids") String ids) {
        this.hospitalintroductionService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "医院简介-通过id查询")
    @ApiOperation(value = "医院简介-通过id查询", notes = "医院简介-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id") String id) {
        Hospitalintroduction hospitalintroduction = hospitalintroductionService.getById(id);
        if (hospitalintroduction == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(hospitalintroduction);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param hospitalintroduction
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, Hospitalintroduction hospitalintroduction) {
        return super.exportXls(request, hospitalintroduction, Hospitalintroduction.class, "医院简介");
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
        return super.importExcel(request, response, Hospitalintroduction.class);
    }

}
