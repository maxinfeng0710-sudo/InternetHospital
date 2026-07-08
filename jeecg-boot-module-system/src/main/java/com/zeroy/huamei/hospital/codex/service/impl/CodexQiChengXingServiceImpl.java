package com.zeroy.huamei.hospital.codex.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.common.BaseQuery;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.resp.ApiJDResult;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.util.JdSignUtil;
import com.zeroy.huamei.hospital.api.qiChengXing.dto.UpAndDownShelvesQiChengXingDTO;
import com.zeroy.huamei.hospital.api.yiLian.dto.UpAndDownShelvesYiLianDTO;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.codex.entity.CodexBaseFile;
import com.zeroy.huamei.hospital.codex.entity.CodexQiChengXing;
import com.zeroy.huamei.hospital.codex.excel.CodexUpdateExcel;
import com.zeroy.huamei.hospital.codex.excel.CodexQiChengXingExcel;
import com.zeroy.huamei.hospital.codex.mapper.CodexQiChengXingMapper;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseFileService;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseService;
import com.zeroy.huamei.hospital.codex.service.ICodexQiChengXingService;
import com.zeroy.huamei.hospital.codex.vo.CodexQiChengXingUploadImage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Description: 原力药品信息表
 * @Author: mxf
 * @Date: 2025-12-26
 */
@Service
@DS("hmService")
@RequiredArgsConstructor
@Slf4j
public class CodexQiChengXingServiceImpl extends ServiceImpl<CodexQiChengXingMapper, CodexQiChengXing> implements ICodexQiChengXingService {

    private final ICodexBaseService codexBaseService;
    private final ICodexBaseFileService codexBaseFileService;

    @Value("${jingdongylj.saltValue}")
    private String SALT_VALUE = "b0a40b24bbf0256b54b1695e8eaf381a";

    @Override
    public IPage<CodexQiChengXing> queryPageList(CodexQuery codexQuery) {
        IPage<CodexQiChengXing> page = new Page<>(codexQuery.getPageNo(), codexQuery.getPageSize());
        IPage<CodexQiChengXing> result = this.getBaseMapper().queryPageList(codexQuery, page);
        if (result.getRecords().size() == 0) {
            return result;
        }
        List<CodexBaseFile> files = codexBaseFileService.listByBaseIds(page.getRecords().stream().map(CodexQiChengXing::getBaseId).collect(Collectors.toList()));
        for (CodexQiChengXing record : result.getRecords()) {
            record.setFiles(files.stream().filter(a->a.getBaseId().equals(record.getBaseId())).map(CodexBaseFile::getFilePath).collect(Collectors.toList()));
        }
        return result;
    }

    @Override
    public IPage<CodexQiChengXingUploadImage> listImageNotUpload(BaseQuery query) {
        IPage<CodexQiChengXingUploadImage> page = new Page<>(query.getPageNo(), query.getPageSize());
        return this.getBaseMapper().listImageNotUpload(page);
    }

    @Override
    public Result<?> importExcel(MultipartFile file, Integer menuId) {
        if (file.isEmpty()) {
            return Result.error("文件为空，请重新上传！");
        }
        InputStream inputstream;
        List<CodexBase> baseSaveList = new ArrayList<>();;
        List<CodexQiChengXing> qichengxingSaveList = new ArrayList<>();;
        List<CodexBase> baseUpdateList = new ArrayList<>();;
        List<CodexQiChengXing> qichengxingUpdateList = new ArrayList<>();;
        try {
            inputstream = file.getInputStream();
            List<CodexQiChengXingExcel> excelList = ExcelImportUtil.importExcel(inputstream, CodexQiChengXingExcel.class, new ImportParams());
            for (CodexQiChengXingExcel codexQiChengXingExcel : excelList) {
                if (!codexQiChengXingExcel.existAllInfo()) {
                    continue;
                }
                CodexQiChengXing CodexQiChengXing = new CodexQiChengXing(codexQiChengXingExcel);
                CodexQiChengXing old = this.getByCodeAndMenuId(CodexQiChengXing.getCode(), menuId);
                if (old == null) {
                    CodexBase base = new CodexBase(codexQiChengXingExcel);
                    base.setMenuId(menuId);
                    baseSaveList.add(base);

                    CodexQiChengXing.setBaseId(base.getId());
                    qichengxingSaveList.add(CodexQiChengXing);
                } else {
                    CodexBase base = new CodexBase(codexQiChengXingExcel);
                    base.setCreateTime(old.getCreateTime());
                    base.setUpdateTime(new Date());
                    base.setId(old.getBaseId());
                    base.setMenuId(old.getMenuId());
                    baseUpdateList.add(base);

                    CodexQiChengXing.setBaseId(base.getId());
                    CodexQiChengXing.setId(old.getId());
                    qichengxingUpdateList.add(CodexQiChengXing);
                }
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return Result.error("文件导入失败:" + e.getMessage());
        } finally {
            try {
                file.getInputStream().close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        if (baseSaveList.size() > 0) {
            this.codexBaseService.saveBatch(baseSaveList);
            this.getBaseMapper().saveQiChengXingList(qichengxingSaveList);
        }
        if (baseUpdateList.size() > 0) {
            this.codexBaseService.updateBatchById(baseUpdateList);
            this.updateBatchById(qichengxingUpdateList);
        }
        return Result.ok("文件导入成功！数据行数：" + (baseSaveList.size() + baseUpdateList.size()));
    }

    private CodexQiChengXing getByCodeAndMenuId(String code, Integer menuId) {
        return this.getBaseMapper().getByCodeAndMenuId(code, menuId);
    }

    @Override
    public List<CodexQiChengXing> getAllInfoUnUpload() {
        return this.getBaseMapper().getAllInfoUnUpload();
    }

    @Override
    public CodexQiChengXing getAllInfoById(Long codexId) {
        return this.getBaseMapper().getAllInfoById(codexId);
    }

    @Override
    public CodexQiChengXing getAllInfoById(String codexId) {
        return this.getBaseMapper().getAllInfoById(codexId);
    }

    @Override
    public Result<?> updateExcel(MultipartFile file, Integer menuId) {
        if (file.isEmpty()) {
            return Result.error("文件为空，请重新上传！");
        }
        if (menuId == null) {
            return Result.error("目录标识不能为空！");
        }
        InputStream inputstream;
        List<CodexBase> baseUpdateList = new ArrayList<>();;
        try {
            inputstream = file.getInputStream();
            List<CodexUpdateExcel> excelList = ExcelImportUtil.importExcel(inputstream, CodexUpdateExcel.class, new ImportParams());
            for (CodexUpdateExcel updateExcel : excelList) {
                if (!updateExcel.existAllInfo()) {
                    continue;
                }
                List<CodexQiChengXing> list = this.list(new LambdaQueryWrapper<CodexQiChengXing>().eq(CodexQiChengXing::getCode, updateExcel.getCode()));
                if(list.size() == 0 ){
                    continue;
                }
                List<CodexBase> codexBases = codexBaseService.list(new LambdaQueryWrapper<CodexBase>().eq(CodexBase::getMenuId, menuId).in(CodexBase::getId, list.stream().map(CodexQiChengXing::getBaseId).collect(Collectors.toList())));
                if(codexBases.size() == 0 ){
                    continue;
                }
                CodexBase codexBase = codexBases.get(0);
                codexBase.setStock(updateExcel.getStock());
                codexBase.setUpdateTime(new Date());
                baseUpdateList.add(codexBase);
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return Result.error("文件导入失败:" + e.getMessage());
        } finally {
            try {
                file.getInputStream().close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        if (baseUpdateList.size() > 0) {
            this.codexBaseService.updateBatchById(baseUpdateList);
        }
        return Result.ok("文件导入成功！数据行数：" + (baseUpdateList.size()));
    }

    @Override
    public ApiJDResult upAndDownYiLianShelves(String data) {
        Boolean flag = JdSignUtil.checkSign(JSON.parseObject(data), SALT_VALUE);
        if(!flag){
            return ApiJDResult.fail(ApiJDResult.CodeEnum.YANQIAN_ERROR);
        }
        UpAndDownShelvesQiChengXingDTO upAndDownShelvesQiChengXingDTO = JSONObject.parseObject(data, UpAndDownShelvesQiChengXingDTO.class);
        //log.info("upAndDownShelves：{}", upAndDownShelvesQiChengXingDTO);
        List<CodexQiChengXing> list = this.list(new LambdaQueryWrapper<CodexQiChengXing>()
                .eq(CodexQiChengXing::getCode, upAndDownShelvesQiChengXingDTO.getDrugNo()));
        for(CodexQiChengXing CodexQiChengXing : list){
            CodexBase codexBase = codexBaseService.getById(CodexQiChengXing.getBaseId());
            codexBase.setIsEnabled(upAndDownShelvesQiChengXingDTO.getState());
            codexBaseService.updateById(codexBase);
        }
        return ApiJDResult.success(null);
    }
}
