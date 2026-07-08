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
import com.zeroy.huamei.hospital.api.yiLian.dto.UpAndDownShelvesYiLianDTO;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.codex.entity.CodexBaseFile;
import com.zeroy.huamei.hospital.codex.entity.CodexYuanLi;
import com.zeroy.huamei.hospital.codex.excel.CodexYuanLiExcel;
import com.zeroy.huamei.hospital.codex.excel.CodexUpdateExcel;
import com.zeroy.huamei.hospital.codex.mapper.CodexYuanLiMapper;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseFileService;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseService;
import com.zeroy.huamei.hospital.codex.service.ICodexYuanLiService;
import com.zeroy.huamei.hospital.codex.vo.CodexYuanLiUploadImage;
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
 * @Author: qyw
 * @Date: 2025-04-14
 */
@Service
@DS("hmService")
@RequiredArgsConstructor
@Slf4j
public class CodexYuanLiServiceImpl extends ServiceImpl<CodexYuanLiMapper, CodexYuanLi> implements ICodexYuanLiService {

    private final ICodexBaseService codexBaseService;
    private final ICodexBaseFileService codexBaseFileService;

    @Value("${jingdongylj.saltValue}")
    private String SALT_VALUE = "b0a40b24bbf0256b54b1695e8eaf381a";

    @Override
    public IPage<CodexYuanLi> queryPageList(CodexQuery codexQuery) {
        IPage<CodexYuanLi> page = new Page<>(codexQuery.getPageNo(), codexQuery.getPageSize());
        IPage<CodexYuanLi> result = this.getBaseMapper().queryPageList(codexQuery, page);
        if (result.getRecords().size() == 0) {
            return result;
        }
        List<CodexBaseFile> files = codexBaseFileService.listByBaseIds(page.getRecords().stream().map(CodexYuanLi::getBaseId).collect(Collectors.toList()));
        for (CodexYuanLi record : result.getRecords()) {
            record.setFiles(files.stream().filter(a->a.getBaseId().equals(record.getBaseId())).map(CodexBaseFile::getFilePath).collect(Collectors.toList()));
        }
        return result;
    }

    @Override
    public IPage<CodexYuanLiUploadImage> listImageNotUpload(BaseQuery query) {
        IPage<CodexYuanLiUploadImage> page = new Page<>(query.getPageNo(), query.getPageSize());
        return this.getBaseMapper().listImageNotUpload(page);
    }

    @Override
    public Result<?> importExcel(MultipartFile file, Integer menuId) {
        if (file.isEmpty()) {
            return Result.error("文件为空，请重新上传！");
        }
        InputStream inputstream;
        List<CodexBase> baseSaveList = new ArrayList<>();;
        List<CodexYuanLi> yuanLiSaveList = new ArrayList<>();;
        List<CodexBase> baseUpdateList = new ArrayList<>();;
        List<CodexYuanLi> yuanLiUpdateList = new ArrayList<>();;
        try {
            inputstream = file.getInputStream();
            List<CodexYuanLiExcel> excelList = ExcelImportUtil.importExcel(inputstream, CodexYuanLiExcel.class, new ImportParams());
            for (CodexYuanLiExcel CodexYuanLiExcel : excelList) {
                if (!CodexYuanLiExcel.existAllInfo()) {
                    continue;
                }
                CodexYuanLi CodexYuanLi = new CodexYuanLi(CodexYuanLiExcel);
                CodexYuanLi old = this.getByCodeAndMenuId(CodexYuanLi.getCode(), menuId);
                if (old == null) {
                    CodexBase base = new CodexBase(CodexYuanLiExcel);
                    base.setMenuId(menuId);
                    baseSaveList.add(base);

                    CodexYuanLi.setBaseId(base.getId());
                    yuanLiSaveList.add(CodexYuanLi);
                } else {
                    CodexBase base = new CodexBase(CodexYuanLiExcel);
                    base.setCreateTime(old.getCreateTime());
                    base.setUpdateTime(new Date());
                    base.setId(old.getBaseId());
                    base.setMenuId(old.getMenuId());
                    baseUpdateList.add(base);

                    CodexYuanLi.setBaseId(base.getId());
                    CodexYuanLi.setId(old.getId());
                    yuanLiUpdateList.add(CodexYuanLi);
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
            this.getBaseMapper().saveYuanLiList(yuanLiSaveList);
        }
        if (baseUpdateList.size() > 0) {
            this.codexBaseService.updateBatchById(baseUpdateList);
            this.updateBatchById(yuanLiUpdateList);
        }
        return Result.ok("文件导入成功！数据行数：" + (baseSaveList.size() + baseUpdateList.size()));
    }

    private CodexYuanLi getByCodeAndMenuId(String code, Integer menuId) {
        return this.getBaseMapper().getByCodeAndMenuId(code, menuId);
    }

    @Override
    public List<CodexYuanLi> getAllInfoUnUpload() {
        return this.getBaseMapper().getAllInfoUnUpload();
    }

    @Override
    public CodexYuanLi getAllInfoById(Long codexId) {
        return this.getBaseMapper().getAllInfoById(codexId);
    }

    @Override
    public CodexYuanLi getAllInfoById(String codexId) {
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
                List<CodexYuanLi> list = this.list(new LambdaQueryWrapper<CodexYuanLi>().eq(CodexYuanLi::getCode, updateExcel.getCode()));
                if(list.size() == 0 ){
                    continue;
                }
                List<CodexBase> codexBases = codexBaseService.list(new LambdaQueryWrapper<CodexBase>().eq(CodexBase::getMenuId, menuId).in(CodexBase::getId, list.stream().map(CodexYuanLi::getBaseId).collect(Collectors.toList())));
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

    public ApiJDResult upAndDownYiLianShelves(String data) {
        JSONObject outerJson = JSON.parseObject(data);
        Boolean flag = JdSignUtil.checkSign(outerJson, SALT_VALUE);
        if(!flag){
            return ApiJDResult.fail(ApiJDResult.CodeEnum.YANQIAN_ERROR);
        }
        String innerDataStr = outerJson.getString("data");
        String realJsonStr = JSON.parseObject(innerDataStr, String.class);
        JSONObject innerJson = JSON.parseObject(realJsonStr);
        JSONObject realData = innerJson.getJSONObject("data");
        UpAndDownShelvesYiLianDTO dto = JSONObject.toJavaObject(realData, UpAndDownShelvesYiLianDTO.class);
        List<CodexYuanLi> list = this.list(new LambdaQueryWrapper<CodexYuanLi>()
                .eq(CodexYuanLi::getCode, dto.getDrugNo()));
        for(CodexYuanLi codexYuanLi : list){
            CodexBase codexBase = codexBaseService.getById(codexYuanLi.getBaseId());
            codexBase.setIsEnabled(dto.getState());
            codexBaseService.updateById(codexBase);
        }
        return ApiJDResult.success(null);
    }

    public static void main(String[] args) {
        String innerDataStr = "\"{\\\"channelNo\\\":\\\"15169833456182811\\\",\\\"data\\\":{\\\"drugNo\\\":\\\"1025106\\\",\\\"source\\\":\\\"YL\\\",\\\"state\\\":\\\"0\\\"},\\\"requestId\\\":\\\"29c7c964-8fe4-4fa7-9480-6f2a4df53bff\\\",\\\"sign\\\":\\\"dd21ce17222960f8c4d15b354279f7b9d0e127c6a2c4c4af208819b6527e8a0a\\\",\\\"timeStamp\\\":1778294417724}\"";

        // 关键修复：先解析成字符串，去掉外层引号
        String realJsonStr = JSON.parseObject(innerDataStr, String.class);
        JSONObject innerJson = JSON.parseObject(realJsonStr);
        JSONObject realData = innerJson.getJSONObject("data");
        UpAndDownShelvesYiLianDTO dto = JSONObject.toJavaObject(realData, UpAndDownShelvesYiLianDTO.class);
        System.out.println(dto);
    }
}
