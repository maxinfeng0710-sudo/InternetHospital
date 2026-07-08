package com.zeroy.huamei.hospital.codex.controller;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.codex.entity.CodexFusx;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import com.zeroy.huamei.hospital.codex.req.CodexQueryReq;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseService;
import com.zeroy.huamei.hospital.codex.service.ICodexFusxService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.Date;
import java.util.UUID;

/**
 * @Description: 福寿享药品信息表
 * @Author: lty
 * @Date: 2023-04-17
 */
@Api(tags = "福寿享药品维护")
@RestController
@RequestMapping("/codexFusx")
@Slf4j
@AllArgsConstructor
public class CodexFusxController {

    private final ICodexFusxService codexFusxService;
    private final ICodexBaseService codexBaseService;

    /**
     * 分页列表查询
     */
    @AutoLog(value = "药品维护-分页列表查询")
    @ApiOperation(value = "药品维护-分页列表查询", notes = "药品维护-分页列表查询")
    @GetMapping(value = "/list/{menuId}")
    public Result<?> queryPageList(@PathVariable("menuId") Integer menuId, CodexQueryReq codexQuery) {
//        codexQuery.setMenuId(menuId);
        CodexQuery cQuery = new CodexQuery();
        cQuery.setMenuId(menuId);
        BeanUtil.copyProperties(codexQuery, cQuery);
        IPage<CodexFusx> pageList = codexFusxService.queryPageList(cQuery);
        return Result.OK(pageList);
    }

    /**
     * 添加
     */
    @AutoLog(value = "药品维护-添加")
    @ApiOperation(value = "药品维护-添加", notes = "药品维护-添加")
    @PostMapping(value = "/add/{menuId}")
    public Result<?> add(@PathVariable("menuId") Integer menuId, @RequestBody CodexFusx codex) {
        codexBaseService.controlCategory(codex.getGeneralName());
        CodexBase base = new CodexBase(codex);
        base.setId(UUID.randomUUID().getLeastSignificantBits() & Long.MAX_VALUE);
        base.setCreateTime(new Date());
        base.setMenuId(menuId);
        codexBaseService.save(base);
        codex.setBaseId(base.getId());
        codexFusxService.save(codex);
        return Result.OK("添加成功！");
    }

    /**
     * 编辑
     */
    @AutoLog(value = "药品维护-编辑")
    @ApiOperation(value = "药品维护-编辑", notes = "药品维护-编辑")
    @PutMapping(value = "/edit")
    public Result<?> edit(@RequestBody CodexFusx codex) {
        codexBaseService.controlCategory(codex.getGeneralName());
        CodexBase base = new CodexBase(codex);
        base.setUpdateTime(new Date());
        base.setIsUpload(false);
        codexBaseService.updateById(base);
        codex.setBaseId(base.getId());
        codexFusxService.updateById(codex);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     */
    @AutoLog(value = "药品维护-通过id删除")
    @ApiOperation(value = "药品维护-通过id删除", notes = "药品维护-通过id删除")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam(name = "id") String id) {
        CodexFusx fusx = codexFusxService.getById(id);
        codexBaseService.removeById(fusx.getBaseId());
        codexFusxService.removeById(id);
        return Result.OK("删除成功!");
    }


    /**
     * 通过excel导入数据
     */
    @PostMapping("/importExcel/{menuId}")
    public Result<?> importExcel(@PathVariable("menuId") Integer menuId, MultipartFile file) {
        return codexFusxService.importExcel(file, menuId);
    }

    /**
     * 通过excel批量更新库存
     */
    @PostMapping("/updateExcel/{menuId}")
    public Result<?> updateExcel(@PathVariable("menuId") Integer menuId, MultipartFile file) {
        return codexFusxService.updateExcel(file, menuId);
    }

    /**
     * 库存初始化
     */
    @AutoLog(value = "库存初始化")
    @ApiOperation(value = "库存初始化", notes = "库存初始化")
    @PostMapping(value = "/initializeCodex/{menuId}")
    public Result<?> initializeCodex(@PathVariable("menuId") Integer menuId) {
        if(menuId == null){
            return Result.error("目录ID不能为空!");
        }
        LambdaUpdateWrapper<CodexBase> wrapper = new LambdaUpdateWrapper<CodexBase>()
                .eq(CodexBase::getMenuId, menuId)
                .set(CodexBase::getStock, BigDecimal.ZERO);
        codexBaseService.update(wrapper);
        return Result.OK("编辑成功!");
    }
}
