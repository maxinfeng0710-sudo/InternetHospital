package com.zeroy.huamei.hospital.codex.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.codex.entity.CodexHfqc;
import com.zeroy.huamei.hospital.codex.excel.CodexHfqcExcel;
import com.zeroy.huamei.hospital.codex.excel.CodexUpdateExcel;
import com.zeroy.huamei.hospital.codex.mapper.CodexHfqcMapper;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseService;
import com.zeroy.huamei.hospital.codex.service.ICodexHfqcService;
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
 * @Description: 汇方千草药品信息表
 * @Author: qyw
 * @Date: 2024-03-11
 */
@Service
@DS("hmService")
@RequiredArgsConstructor
@Slf4j
public class CodexHfqcServiceImpl extends ServiceImpl<CodexHfqcMapper, CodexHfqc> implements ICodexHfqcService {

    private final ICodexBaseService codexBaseService;

    @Override
    public IPage<CodexHfqc> queryPageList(CodexQuery codexQuery) {
        IPage<CodexHfqc> page = new Page<>(codexQuery.getPageNo(), codexQuery.getPageSize());
        return this.getBaseMapper().queryPageList(codexQuery, page);
    }

    @Override
    public Result<?> importExcel(MultipartFile file, Integer menuId) {
        if (file.isEmpty()) {
            return Result.error("文件为空，请重新上传！");
        }
        InputStream inputstream;
        List<CodexBase> baseSaveList = new ArrayList<>();;
        List<CodexHfqc> hfqcSaveList = new ArrayList<>();;
        List<CodexBase> baseUpdateList = new ArrayList<>();;
        List<CodexHfqc> hfqcUpdateList = new ArrayList<>();;
        try {
            inputstream = file.getInputStream();
            List<CodexHfqcExcel> excelList = ExcelImportUtil.importExcel(inputstream, CodexHfqcExcel.class, new ImportParams());
            for (CodexHfqcExcel codexRenzExcel : excelList) {
                if (!codexRenzExcel.existAllInfo()) {
                    continue;
                }
                CodexHfqc codexHfqc = new CodexHfqc(codexRenzExcel);
                CodexHfqc old = this.getByCodeAndMenuId(codexHfqc.getCode(), menuId);
                if (old == null) {
                    CodexBase base = new CodexBase(codexRenzExcel);
                    base.setMenuId(menuId);
                    baseSaveList.add(base);
                    codexHfqc.setBaseId(base.getId());
                    hfqcSaveList.add(codexHfqc);
                } else {
                    CodexBase base = new CodexBase(codexRenzExcel);
                    base.setCreateTime(old.getCreateTime());
                    base.setUpdateTime(new Date());
                    base.setId(old.getBaseId());
                    baseUpdateList.add(base);
                    codexHfqc.setBaseId(base.getId());
                    codexHfqc.setId(old.getId());
                    hfqcUpdateList.add(codexHfqc);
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
            this.getBaseMapper().saveHfqcList(hfqcSaveList);
        }
        if (baseUpdateList.size() > 0) {
            this.codexBaseService.updateBatchById(baseUpdateList);
            this.updateBatchById(hfqcUpdateList);
        }
        return Result.ok("文件导入成功！数据行数：" + (baseSaveList.size() + baseUpdateList.size()));
    }

    private CodexHfqc getByCodeAndMenuId(String code, Integer menuId) {
        return this.getBaseMapper().getByCodeAndMenuId(code, menuId);
    }

    @Override
    public List<CodexHfqc> getAllInfoUnUpload() {
        return this.getBaseMapper().getAllInfoUnUpload();
    }

    @Override
    public CodexHfqc getAllInfoById(Long codexId) {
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
                List<CodexHfqc> list = this.list(new LambdaQueryWrapper<CodexHfqc>().eq(CodexHfqc::getCode, updateExcel.getCode()));
                if(list.size() == 0 ){
                    continue;
                }
                List<CodexBase> codexBases = codexBaseService.list(new LambdaQueryWrapper<CodexBase>().eq(CodexBase::getMenuId, menuId).in(CodexBase::getId, list.stream().map(CodexHfqc::getBaseId).collect(Collectors.toList())));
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
