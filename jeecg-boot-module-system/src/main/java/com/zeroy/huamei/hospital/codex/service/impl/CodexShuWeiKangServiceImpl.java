package com.zeroy.huamei.hospital.codex.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.common.BaseQuery;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.codex.entity.CodexBaseFile;
import com.zeroy.huamei.hospital.codex.entity.CodexShuWeiKang;
import com.zeroy.huamei.hospital.codex.excel.CodexShuWeiKangExcel;
import com.zeroy.huamei.hospital.codex.excel.CodexUpdateExcel;
import com.zeroy.huamei.hospital.codex.mapper.CodexShuWeiKangMapper;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseFileService;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseService;
import com.zeroy.huamei.hospital.codex.service.ICodexShuWeiKangService;
import com.zeroy.huamei.hospital.codex.vo.CodexShuWeiKangUploadImage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Description: 数维康药品信息表
 * @Author: mxf
 * @Date: 2025/11/21
 */
@Service
@DS("hmService")
@RequiredArgsConstructor
@Slf4j
public class CodexShuWeiKangServiceImpl extends ServiceImpl<CodexShuWeiKangMapper, CodexShuWeiKang> implements ICodexShuWeiKangService {

    private final ICodexBaseService codexBaseService;
    private final ICodexBaseFileService codexBaseFileService;

    @Override
    public IPage<CodexShuWeiKang> queryPageList(CodexQuery codexQuery) {
        IPage<CodexShuWeiKang> page = new Page<>(codexQuery.getPageNo(), codexQuery.getPageSize());
        IPage<CodexShuWeiKang> result = this.getBaseMapper().queryPageList(codexQuery, page);
        if (result.getRecords().size() == 0) {
            return result;
        }
        List<CodexBaseFile> files = codexBaseFileService.listByBaseIds(page.getRecords().stream().map(CodexShuWeiKang::getBaseId).collect(Collectors.toList()));
        for (CodexShuWeiKang record : result.getRecords()) {
            record.setFiles(files.stream().filter(a->a.getBaseId().equals(record.getBaseId())).map(CodexBaseFile::getFilePath).collect(Collectors.toList()));
        }
        return result;
    }

    @Override
    public IPage<CodexShuWeiKangUploadImage> listImageNotUpload(BaseQuery query) {
        IPage<CodexShuWeiKangUploadImage> page = new Page<>(query.getPageNo(), query.getPageSize());
        return this.getBaseMapper().listImageNotUpload(page);
    }

    @Override
    public Result<?> importExcel(MultipartFile file, Integer menuId) {
        if (file.isEmpty()) {
            return Result.error("文件为空，请重新上传！");
        }
        InputStream inputstream;
        List<CodexBase> baseSaveList = new ArrayList<>();
        List<CodexShuWeiKang> shuWeiKangSaveList = new ArrayList<>();
        List<CodexBase> baseUpdateList = new ArrayList<>();;
        List<CodexShuWeiKang> shuWeiKangUpdateList = new ArrayList<>();
        try {
            inputstream = file.getInputStream();
            List<CodexShuWeiKangExcel> excelList = ExcelImportUtil.importExcel(inputstream, CodexShuWeiKangExcel.class, new ImportParams());
            for (CodexShuWeiKangExcel codexShuWeiKangExcel : excelList) {
                if (!codexShuWeiKangExcel.existAllInfo()) {
                    continue;
                }
                CodexShuWeiKang codexShuWeiKang = new CodexShuWeiKang(codexShuWeiKangExcel);
                CodexShuWeiKang old = this.getByCodeAndMenuId(codexShuWeiKang.getCode(), menuId);
                if (old == null) {
                    CodexBase base = new CodexBase(codexShuWeiKangExcel);
                    base.setMenuId(menuId);
                    baseSaveList.add(base);

                    codexShuWeiKang.setBaseId(base.getId());
                    shuWeiKangSaveList.add(codexShuWeiKang);
                } else {
                    CodexBase base = new CodexBase(codexShuWeiKangExcel);
                    base.setCreateTime(old.getCreateTime());
                    base.setUpdateTime(new Date());
                    base.setId(old.getBaseId());
                    base.setMenuId(old.getMenuId());
                    baseUpdateList.add(base);

                    codexShuWeiKang.setBaseId(base.getId());
                    codexShuWeiKang.setId(old.getId());
                    shuWeiKangUpdateList.add(codexShuWeiKang);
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
            this.getBaseMapper().saveShuWeiKangList(shuWeiKangSaveList);
        }
        if (baseUpdateList.size() > 0) {
            this.codexBaseService.updateBatchById(baseUpdateList);
            this.updateBatchById(shuWeiKangUpdateList);
        }
        return Result.ok("文件导入成功！数据行数：" + (baseSaveList.size() + baseUpdateList.size()));
    }

    private CodexShuWeiKang getByCodeAndMenuId(String code, Integer menuId) {
        return this.getBaseMapper().getByCodeAndMenuId(code, menuId);
    }

    @Override
    public List<CodexShuWeiKang> getAllInfoUnUpload() {
        return this.getBaseMapper().getAllInfoUnUpload();
    }

    @Override
    public CodexShuWeiKang getAllInfoById(Long codexId) {
        return this.getBaseMapper().getAllInfoById(codexId);
    }

    @Override
    public CodexShuWeiKang getAllInfoById(String codexId) {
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
                List<CodexShuWeiKang> list = this.list(
                        new LambdaQueryWrapper<CodexShuWeiKang>()
                                .eq(CodexShuWeiKang::getCode, updateExcel.getCode()));
                if(list.size() == 0 ){
                    continue;
                }
                List<CodexBase> codexBases = codexBaseService.list(
                        new LambdaQueryWrapper<CodexBase>()
                                .eq(CodexBase::getMenuId, menuId).in(CodexBase::getId, list.stream()
                                        .map(CodexShuWeiKang::getBaseId)
                                        .collect(Collectors.toList())));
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
}
