package com.zeroy.huamei.hospital.codex.controller;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeroy.huamei.common.BaseQuery;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.codex.entity.CodexBaseFile;
import com.zeroy.huamei.hospital.codex.entity.CodexYuanLi;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import com.zeroy.huamei.hospital.codex.req.CodexQueryReq;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseFileService;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseService;
import com.zeroy.huamei.hospital.codex.service.ICodexYuanLiService;
import com.zeroy.huamei.hospital.codex.vo.CodexYuanLiUploadImage;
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
 * @Description: 原力药品信息表
 * @Author: qyw
 * @Date: 2025-04-14
 */
@Api(tags = "原力药品维护")
@RestController
@RequestMapping("/codexYuanLi")
@Slf4j
@AllArgsConstructor
public class CodexYuanLiController {

    private final ICodexYuanLiService codexYuanLiService;
    private final ICodexBaseService codexBaseService;
    private final ICodexBaseFileService codexBaseFileService;

    /**
     * 分页列表查询
     */
    @AutoLog(value = "药品维护-分页列表查询")
    @ApiOperation(value = "药品维护-分页列表查询", notes = "药品维护-分页列表查询")
    @GetMapping(value = "/list/{menuId}")
    public Result<?> queryPageList(@PathVariable("menuId") Integer menuId, CodexQueryReq codexQuery) {
        CodexQuery cQuery = new CodexQuery();
        BeanUtil.copyProperties(codexQuery, cQuery);
        cQuery.setMenuId(menuId);
        IPage<CodexYuanLi> pageList = codexYuanLiService.queryPageList(cQuery);
        return Result.OK(pageList);
    }

    /**
     * 查询有库存、非处方、且未上传图片的药品数据
     */
    @AutoLog(value = "药品维护-需上传图片的药品列表查询")
    @ApiOperation(value = "药品维护-需上传图片的药品列表查询", notes = "药品维护-需上传图片的药品列表查询")
    @GetMapping(value = "/listImageNotUpload")
    public Result<?> listImageNotUpload(BaseQuery query) {
        IPage<CodexYuanLiUploadImage> pageList = codexYuanLiService.listImageNotUpload(query);
        return Result.OK(pageList);
    }

    /**
     * H5图片上传
     */
    @AutoLog(value = "药品维护-图片上传")
    @ApiOperation(value = "药品维护-图片上传", notes = "药品维护-图片上传")
    @PostMapping(value = "/uploadImage")
    public Result<?> uploadImage(@RequestBody CodexBaseFile file) {
        if (file.getBaseId() == null || file.getFilePath() == null) {
            return Result.error("请先上传图片！");
        }
        file.setType(CodexBaseFile.TYPE_TITLE);
        codexBaseFileService.save(file);
        return Result.OK();
    }

    /**
     * 添加
     */
    @AutoLog(value = "药品维护-添加")
    @ApiOperation(value = "药品维护-添加", notes = "药品维护-添加")
    @PostMapping(value = "/add/{menuId}")
    public Result<?> add(@PathVariable("menuId") Integer menuId, @RequestBody CodexYuanLi codex) {
        CodexBase base = new CodexBase(codex);
        base.setId(UUID.randomUUID().getLeastSignificantBits() & Long.MAX_VALUE);
        base.setMenuId(menuId);
        base.setCreateTime(new Date());
        codexBaseService.save(base);
        codex.setBaseId(base.getId());
        codexYuanLiService.save(codex);
        codexBaseFileService.updateFile(codex);
        return Result.OK("添加成功！");
    }

    /**
     * 编辑
     */
    @AutoLog(value = "药品维护-编辑")
    @ApiOperation(value = "药品维护-编辑", notes = "药品维护-编辑")
    @PutMapping(value = "/edit")
    public Result<?> edit(@RequestBody CodexYuanLi codex) {
        CodexBase base = new CodexBase(codex);
        base.setUpdateTime(new Date());
        base.setIsUpload(false);
        codexBaseService.updateById(base);
        codex.setBaseId(base.getId());
        codexYuanLiService.updateById(codex);
        codexBaseFileService.updateFile(codex);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     */
    @AutoLog(value = "药品维护-通过id删除")
    @ApiOperation(value = "药品维护-通过id删除", notes = "药品维护-通过id删除")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam(name = "id") String id) {
        CodexYuanLi YuanLi = codexYuanLiService.getById(id);
        codexBaseService.removeById(YuanLi.getBaseId());
        codexYuanLiService.removeById(id);
        codexBaseFileService.removeFile(YuanLi.getBaseId());
        return Result.OK("删除成功!");
    }


    /**
     * 通过excel导入数据
     */
    @PostMapping("/importExcel/{menuId}")
    public Result<?> importExcel(@PathVariable("menuId") Integer menuId, MultipartFile file) {
        return codexYuanLiService.importExcel(file, menuId);
    }

    /**
     * 通过excel批量更新库存
     */
    @PostMapping("/updateExcel/{menuId}")
    public Result<?> updateExcel(@PathVariable("menuId") Integer menuId, MultipartFile file) {
        return codexYuanLiService.updateExcel(file, menuId);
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
