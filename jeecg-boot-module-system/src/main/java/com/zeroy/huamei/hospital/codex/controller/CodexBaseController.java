package com.zeroy.huamei.hospital.codex.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.codex.req.CodexBaseReq;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;

/**
 * @Description: 药品基本信息表
 * @Author: lty
 * @Date: 2022-09-13
 */
@Api(tags = "药品基本信息")
@RestController
@RequestMapping("/codexBase")
@Slf4j
@AllArgsConstructor
public class CodexBaseController extends JeecgController<CodexBase, ICodexBaseService> {

    private final ICodexBaseService codexBaseService;

    /**
     * 分页列表查询
     */
    @AutoLog(value = "药品维护-分页列表查询")
    @ApiOperation(value = "药品维护-分页列表查询", notes = "药品维护-分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(CodexBaseReq codexBase,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
//        QueryWrapper<CodexBase> queryWrapper = QueryGenerator.initQueryWrapper(codexBase, req.getParameterMap());
        LambdaQueryWrapper<CodexBase> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        if(null != codexBase.getGeneralName() && !codexBase.getGeneralName().equals("**")){
            String generalName = StrUtil.replace(codexBase.getGeneralName(), "*", "");
            lambdaQueryWrapper.like(CodexBase::getGeneralName, generalName);
        }
        if(null != codexBase.getSource()){
            lambdaQueryWrapper.eq(CodexBase::getSource, codexBase.getSource());
        }
        Page<CodexBase> page = new Page<>(pageNo, pageSize);
        IPage<CodexBase> pageList = codexBaseService.page(page, lambdaQueryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "药品维护-通过id查询")
    @ApiOperation(value = "药品维护-通过id查询", notes = "药品维护-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id") String id) {
        CodexBase codexBase = codexBaseService.getById(id);
        if (codexBase == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(codexBase);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param codexBase
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CodexBase codexBase) {
        return super.exportXls(request, codexBase, CodexBase.class, "药品维护");
    }

    /**
     * 单个标品同步
     */
    @GetMapping("/sync")
    public Result<?> sync(CodexBase codexBase) {
        return codexBaseService.sync(codexBase);
    }
}
