package com.zeroy.huamei.hospital.codex.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.codex.entity.CodexRenz;
import com.zeroy.huamei.hospital.codex.excel.CodexRenzExcel;
import com.zeroy.huamei.hospital.codex.excel.CodexUpdateExcel;
import com.zeroy.huamei.hospital.codex.mapper.CodexRenzMapper;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseService;
import com.zeroy.huamei.hospital.codex.service.ICodexRenzService;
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
 * @Description: 仁正药品信息表
 * @Author: lty
 * @Date: 2023-09-13
 */
@Service
@DS("hmService")
@RequiredArgsConstructor
@Slf4j
public class CodexRenzServiceImpl extends ServiceImpl<CodexRenzMapper, CodexRenz> implements ICodexRenzService {

    private final ICodexBaseService codexBaseService;

    @Override
    public IPage<CodexRenz> queryPageList(CodexQuery codexQuery) {
        IPage<CodexRenz> page = new Page<>(codexQuery.getPageNo(), codexQuery.getPageSize());
        return this.getBaseMapper().queryPageList(codexQuery, page);
    }

    @Override
    public Result<?> importExcel(MultipartFile file, Integer menuId) {
        if (file.isEmpty()) {
            return Result.error("文件为空，请重新上传！");
        }
        InputStream inputstream;
        List<CodexBase> baseSaveList = new ArrayList<>();;
        List<CodexRenz> renzSaveList = new ArrayList<>();;
        List<CodexBase> baseUpdateList = new ArrayList<>();;
        List<CodexRenz> renzUpdateList = new ArrayList<>();;
        try {
            inputstream = file.getInputStream();
            List<CodexRenzExcel> excelList = ExcelImportUtil.importExcel(inputstream, CodexRenzExcel.class, new ImportParams());
            for (CodexRenzExcel codexRenzExcel : excelList) {
                if (!codexRenzExcel.existAllInfo()) {
                    continue;
                }
                CodexRenz codexRenz = new CodexRenz(codexRenzExcel);
                CodexRenz old = this.getByCodeAndMenuId(codexRenz.getCode(), menuId);
                if (old == null) {
                    CodexBase base = new CodexBase(codexRenzExcel);
                    base.setMenuId(menuId);
                    baseSaveList.add(base);

                    codexRenz.setBaseId(base.getId());
                    renzSaveList.add(codexRenz);
                } else {
                    CodexBase base = new CodexBase(codexRenzExcel);
                    base.setCreateTime(old.getCreateTime());
                    base.setUpdateTime(new Date());
                    base.setId(old.getBaseId());
                    baseUpdateList.add(base);

                    codexRenz.setBaseId(base.getId());
                    codexRenz.setId(old.getId());
                    renzUpdateList.add(codexRenz);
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
            this.getBaseMapper().saveRenzList(renzSaveList);
        }
        if (baseUpdateList.size() > 0) {
            this.codexBaseService.updateBatchById(baseUpdateList);
            this.updateBatchById(renzUpdateList);
        }
        return Result.ok("文件导入成功！数据行数：" + (baseSaveList.size() + baseUpdateList.size()));
    }

    private CodexRenz getByCodeAndMenuId(String code, Integer menuId) {
        return this.getBaseMapper().getByCodeAndMenuId(code, menuId);
    }

    @Override
    public List<CodexRenz> getAllInfoUnUpload() {
        return this.getBaseMapper().getAllInfoUnUpload();
    }

    @Override
    public CodexRenz getAllInfoById(Long codexId) {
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
                List<CodexRenz> list = this.list(new LambdaQueryWrapper<CodexRenz>().eq(CodexRenz::getCode, updateExcel.getCode()));
                if(list.size() == 0 ){
                    continue;
                }
                List<CodexBase> codexBases = codexBaseService.list(new LambdaQueryWrapper<CodexBase>().eq(CodexBase::getMenuId, menuId).in(CodexBase::getId, list.stream().map(CodexRenz::getBaseId).collect(Collectors.toList())));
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
