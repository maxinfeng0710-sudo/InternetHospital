package com.zeroy.huamei.hospital.codex.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.codex.entity.CodexBaseFile;
import com.zeroy.huamei.hospital.codex.entity.CodexWeibaoAggregate;
import com.zeroy.huamei.hospital.codex.excel.CodexUpdateExcel;
import com.zeroy.huamei.hospital.codex.excel.CodexWeibaoAggregateExcel;
import com.zeroy.huamei.hospital.codex.mapper.CodexWeibaoAggregateMapper;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseFileService;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseService;
import com.zeroy.huamei.hospital.codex.service.ICodexWeibaoAggregateService;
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
 * @Description: 微保聚合药品信息表
 * @Author: lty
 * @Date: 2024-11-04
 */
@Service
@DS("hmService")
@RequiredArgsConstructor
@Slf4j
public class CodexWeibaoAggregateServiceImpl extends ServiceImpl<CodexWeibaoAggregateMapper, CodexWeibaoAggregate> implements ICodexWeibaoAggregateService {

    private final ICodexBaseService codexBaseService;
    private final ICodexBaseFileService codexBaseFileService;

    @Override
    public IPage<CodexWeibaoAggregate> queryPageList(CodexQuery codexQuery) {
        IPage<CodexWeibaoAggregate> page = new Page<>(codexQuery.getPageNo(), codexQuery.getPageSize());
        IPage<CodexWeibaoAggregate> result = this.getBaseMapper().queryPageList(codexQuery, page);
        if (result.getRecords().size() == 0) {
            return result;
        }
        List<CodexBaseFile> files = codexBaseFileService.listByBaseIds(page.getRecords().stream().map(CodexWeibaoAggregate::getBaseId).collect(Collectors.toList()));
        for (CodexWeibaoAggregate record : result.getRecords()) {
            record.setFiles(files.stream().filter(a->a.getBaseId().equals(record.getBaseId())).map(CodexBaseFile::getFilePath).collect(Collectors.toList()));
        }
        return result;
    }

    @Override
    public List<CodexWeibaoAggregate> getAllInfoUnUpload() {
        return this.getBaseMapper().getAllInfoUnUpload();
    }

    @Override
    public Result<?> importExcel(MultipartFile file, Integer menuId) {
        if (file.isEmpty()) {
            return Result.error("文件为空，请重新上传！");
        }
        InputStream inputstream;
        List<CodexBase> baseSaveList = new ArrayList<>();;
        List<CodexWeibaoAggregate> weibaoAggregateArrayList = new ArrayList<>();;
        List<CodexBase> baseUpdateList = new ArrayList<>();;
        List<CodexWeibaoAggregate> weibaoUpdateList = new ArrayList<>();;
        try {
            inputstream = file.getInputStream();
            List<CodexWeibaoAggregateExcel> excelList = ExcelImportUtil.importExcel(inputstream, CodexWeibaoAggregateExcel.class, new ImportParams());
            for (CodexWeibaoAggregateExcel codexWeibaoAggregateExcel : excelList) {
                if (!codexWeibaoAggregateExcel.existAllInfo()) {
                    continue;
                }
                CodexWeibaoAggregate codexWeibaoAggregate = new CodexWeibaoAggregate(codexWeibaoAggregateExcel);
                CodexWeibaoAggregate old = this.getByCodeAndMenuId(codexWeibaoAggregate.getCode(), menuId);
                if (old == null) {
                    CodexBase base = new CodexBase(codexWeibaoAggregateExcel);
                    base.setMenuId(menuId);
                    baseSaveList.add(base);

                    codexWeibaoAggregate.setBaseId(base.getId());
                    weibaoAggregateArrayList.add(codexWeibaoAggregate);
                } else {
                    CodexBase base = new CodexBase(codexWeibaoAggregateExcel);
                    base.setCreateTime(old.getCreateTime());
                    base.setUpdateTime(new Date());
                    base.setId(old.getBaseId());
                    baseUpdateList.add(base);

                    codexWeibaoAggregate.setBaseId(base.getId());
                    codexWeibaoAggregate.setId(old.getId());
                    weibaoUpdateList.add(codexWeibaoAggregate);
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
            this.getBaseMapper().saveWeibaoList(weibaoAggregateArrayList);
        }
        if (baseUpdateList.size() > 0) {
            this.codexBaseService.updateBatchById(baseUpdateList);
            this.updateBatchById(weibaoUpdateList);
        }
        return Result.ok("文件导入成功！数据行数：" + (baseSaveList.size() + baseUpdateList.size()));
    }

    private CodexWeibaoAggregate getByCodeAndMenuId(String code, Integer menuId) {
        return this.getBaseMapper().getByCodeAndMenuId(code, menuId);
    }

    @Override
    public CodexWeibaoAggregate getAllInfoById(Long codexId) {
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
                List<CodexWeibaoAggregate> list = this.list(new LambdaQueryWrapper<CodexWeibaoAggregate>().eq(CodexWeibaoAggregate::getCode, updateExcel.getCode()));
                if(list.size() == 0 ){
                    continue;
                }
                List<CodexBase> codexBases = codexBaseService.list(new LambdaQueryWrapper<CodexBase>().eq(CodexBase::getMenuId, menuId).in(CodexBase::getId, list.stream().map(CodexWeibaoAggregate::getBaseId).collect(Collectors.toList())));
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
