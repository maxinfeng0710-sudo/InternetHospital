package com.zeroy.huamei.hospital.codex.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeroy.huamei.hospital.codex.entity.CodexWeibao;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import com.zeroy.huamei.hospital.codex.req.CodexQueryReq;
import com.zeroy.huamei.hospital.codex.service.ICodexWeibaoService;
import com.zeroy.huamei.hospital.codex.utils.CodexUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.springframework.web.bind.annotation.*;

/**
 * @Description: 微保药品信息表
 * @Author: lty
 * @Date: 2024-01-22
 */
@Api(tags = "微保药品维护")
@RestController
@RequestMapping("/codexWeibao")
@Slf4j
@AllArgsConstructor
public class CodexWeibaoController {

    private final ICodexWeibaoService codexWeibaoService;
    private final CodexUtils codexUtils;

    /**
     * 分页列表查询
     */
    @AutoLog(value = "药品维护-分页列表查询")
    @ApiOperation(value = "药品维护-分页列表查询", notes = "药品维护-分页列表查询")
    @GetMapping(value = "/list/{menuId}")
    public Result<?> queryPageList(@PathVariable("menuId") Integer menuId, CodexQueryReq codexQueryReq) {
        CodexQuery codexQuery = codexUtils.getCodexQuery(menuId, codexQueryReq);
        IPage<CodexWeibao> pageList = codexWeibaoService.queryPageList(codexQuery);
        return Result.OK(pageList);
    }

    ///**
    // * 添加
    // */
    //@AutoLog(value = "药品维护-添加")
    //@ApiOperation(value = "药品维护-添加", notes = "药品维护-添加")
    //@PostMapping(value = "/add")
    //public Result<?> add(@RequestBody CodexWeibao codex) {
    //    codexWeibaoService.add(codex);
    //    return Result.OK("添加成功！");
    //}
    //
    ///**
    // * 编辑
    // */
    //@AutoLog(value = "药品维护-编辑")
    //@ApiOperation(value = "药品维护-编辑", notes = "药品维护-编辑")
    //@PutMapping(value = "/edit")
    //public Result<?> edit(@RequestBody CodexWeibao codex) {
    //    codexWeibaoService.edit(codex);
    //    return Result.OK("编辑成功!");
    //}



}
