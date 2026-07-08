package com.zeroy.huamei.hospital.frequency.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.frequency.entity.Frequency;
import com.zeroy.huamei.hospital.frequency.req.FrequencyReq;
import com.zeroy.huamei.hospital.frequency.service.IFrequencyService;
import com.zeroy.huamei.hospital.zeroyUserinfo.bo.ZeroyUserinfoBO;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;

/**
 * @Description: 用药频次
 * @Author: lty
 * @Date: 2023-09-05
 */
@Api(tags = "用药频次")
@RestController
@RequestMapping("/frequency")
@RequiredArgsConstructor
@Slf4j
public class FrequencyController extends JeecgController<Frequency, IFrequencyService> {

    private final IFrequencyService frequencyService;
    private final IZeroyUserinfoService zeroyUserinfoService;

    /**
     * 分页列表查询
     */
    @AutoLog(value = "用药频次-分页列表查询")
    @ApiOperation(value = "用药频次-分页列表查询", notes = "用药频次-分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(FrequencyReq frequency,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
//        QueryWrapper<Frequency> queryWrapper = QueryGenerator.initQueryWrapper(frequency, req.getParameterMap());
        QueryWrapper<Frequency> queryWrapper = new QueryWrapper<>();
        try {
            if(null != frequency.getChinesename() && !"**".equals(frequency.getChinesename())){
                String chineseName = StrUtil.replace(frequency.getChinesename(), "*", "");
                queryWrapper.like("chinese_name", chineseName);
            }
            if(null != frequency.getSpellno() && !"**".equals(frequency.getSpellno())){
                String spellNo = StrUtil.replace(frequency.getSpellno(), "*", "");
                queryWrapper.like("spell_no", spellNo);
            }

            ZeroyUserinfoBO user = zeroyUserinfoService.getUserInfoBySystemId();
            if (!user.checkSystemAdmin()) {
                queryWrapper.eq("sys_org_code", user.getSysOrgCode());
            }
        } catch (Exception e) {
            log.error(e.getMessage());
            return Result.error("查询异常");
        }
        Page<Frequency> page = new Page<>(pageNo, pageSize);
        IPage<Frequency> pageList = frequencyService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 获取用药频次
     */
    @RequestMapping("/getAllDosage")
    public Result<?> getAllDosage(@RequestParam("hospitalCode") String hospitalCode,
                                  @RequestParam("useType") Integer useType,
                                  @RequestParam(value = "frequencyType", required = false) Integer frequencyType){
        LambdaQueryWrapper<Frequency> queryWrapper = new LambdaQueryWrapper<Frequency>()
                .eq(Frequency::getSysOrgCode, hospitalCode)
                .eq(Frequency::getUseType, useType);
        if (frequencyType != null) {
            queryWrapper.eq(Frequency::getFrequencyType, frequencyType);
        }
        return Result.OK(frequencyService.list(queryWrapper));
    }

    /**
     * 添加
     */
    @AutoLog(value = "用药频次-添加")
    @ApiOperation(value = "用药频次-添加", notes = "用药频次-添加")
    @PostMapping(value = "/add")
    public Result<?> add(@RequestBody Frequency frequency) {
        frequencyService.save(frequency);
        return Result.OK("添加成功！");
    }

    /**
     * 编辑
     */
    @AutoLog(value = "用药频次-编辑")
    @ApiOperation(value = "用药频次-编辑", notes = "用药频次-编辑")
    @PutMapping(value = "/edit")
    public Result<?> edit(@RequestBody Frequency frequency) {
        frequencyService.updateById(frequency);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     */
    @AutoLog(value = "用药频次-通过id删除")
    @ApiOperation(value = "用药频次-通过id删除", notes = "用药频次-通过id删除")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam("id") String id) {
        frequencyService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     */
    @AutoLog(value = "用药频次-批量删除")
    @ApiOperation(value = "用药频次-批量删除", notes = "用药频次-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    public Result<?> deleteBatch(@RequestParam("ids") String ids) {
        this.frequencyService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     */
    @AutoLog(value = "用药频次-通过id查询")
    @ApiOperation(value = "用药频次-通过id查询", notes = "用药频次-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam("id") String id) {
        Frequency frequency = frequencyService.getById(id);
        if (frequency == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(frequency);
    }

    /**
     * 导出excel
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, Frequency frequency) {
        return super.exportXls(request, frequency, Frequency.class, "用药频次");
    }

    /**
     * 通过excel导入数据
     */
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, Frequency.class);
    }

}
