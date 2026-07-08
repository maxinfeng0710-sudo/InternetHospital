package com.zeroy.huamei.hospital.codex.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.api.jiuzt.entity.CodexSync;
import com.zeroy.huamei.hospital.api.jiuzt.service.ICodexSyncService;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.codex.entity.CodexJiuzt;
import com.zeroy.huamei.hospital.codex.excel.CodexJiuztExcel;
import com.zeroy.huamei.hospital.codex.excel.CodexJiuztSyncExcel;
import com.zeroy.huamei.hospital.codex.mapper.CodexJiuztMapper;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseService;
import com.zeroy.huamei.hospital.codex.service.ICodexJiuztService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Description: 九州通药品信息表
 * @Author: lty
 * @Date: 2022-09-13
 */
@Service
@DS("hmService")
@RequiredArgsConstructor
@Slf4j
public class CodexJiuztServiceImpl extends ServiceImpl<CodexJiuztMapper, CodexJiuzt> implements ICodexJiuztService {

    private final ICodexBaseService codexBaseService;
    private final ICodexSyncService codexSyncService;



    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean add(CodexJiuzt codexJiuzt) {
        CodexBase cb = codexJiuzt;
        codexBaseService.save(cb);
        codexJiuzt.setBaseId(cb.getId());
        this.save(codexJiuzt);
        return true;
    }

    @Override
    public IPage<CodexJiuzt> queryPageList(CodexQuery codexJiuzt) {
        IPage<CodexJiuzt> page = new Page<>(codexJiuzt.getPageNo(), codexJiuzt.getPageSize());
        return this.getBaseMapper().queryPageList(codexJiuzt, page);
    }

    @Override
    public ModelAndView exportXls(CodexQuery codexJiuzt, String title) {

        List<CodexJiuzt> exportList = this.getBaseMapper().queryPageList(codexJiuzt, new Page<>(1, Integer.MAX_VALUE)).getRecords();

        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, title);
        mv.addObject(NormalExcelConstants.CLASS, CodexJiuzt.class);
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        ExportParams exportParams = new ExportParams(title + "报表", "导出人:" + sysUser.getRealname(), title);
//        exportParams.setImageBasePath(upLoadPath);
        mv.addObject(NormalExcelConstants.PARAMS, exportParams);
        mv.addObject(NormalExcelConstants.DATA_LIST, exportList);
        return mv;
    }

    @Override
    public Result<?> importExcel(MultipartFile file, Integer menuId) {
        if (file.isEmpty()) {
            return Result.error("文件为空，请重新上传！");
        }
        InputStream inputstream;
        List<CodexBase> baseList;
        List<CodexJiuzt> jiuztList;
        try {
            inputstream = file.getInputStream();
            List<CodexJiuztExcel> excelList = ExcelImportUtil.importExcel(inputstream, CodexJiuztExcel.class, new ImportParams());
            baseList = new ArrayList<>();
            jiuztList = new ArrayList<>();
            for (CodexJiuztExcel codexJiuztExcel : excelList) {
                if (StrUtil.isBlank(codexJiuztExcel.getCode())) {
                    continue;
                }
                CodexBase base = new CodexBase(codexJiuztExcel);
                base.setMenuId(menuId);
                baseList.add(base);
                CodexJiuzt codexJiuzt = new CodexJiuzt(codexJiuztExcel);
                codexJiuzt.setBaseId(base.getId());
                jiuztList.add(codexJiuzt);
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
        if (baseList.size() > 0) {
            this.codexBaseService.saveBatch(baseList);
            this.getBaseMapper().saveJiuztList(jiuztList);
        }
        return Result.OK("文件导入成功！数据行数：" + baseList.size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> syncExcel(MultipartFile file, Integer menuId) {
        if (file.isEmpty()) {
            return Result.error("文件为空，请重新上传！");
        }
        InputStream inputstream;
        List<CodexSync> list;
        try {
            inputstream = file.getInputStream();
            List<CodexJiuztSyncExcel> excelList = ExcelImportUtil.importExcel(inputstream, CodexJiuztSyncExcel.class, new ImportParams());
            list = excelList.stream().map(CodexSync::new).collect(Collectors.toList());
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
        if (list.size() > 0) {
            codexSyncService.saveBatch(list);
        }
        return Result.OK("文件导入成功！数据行数：" + list.size());
    }

    @Override
    public CodexJiuzt getAllInfoById(Long baseCodexId) {
        return this.getBaseMapper().selectByBaseCodexId(baseCodexId);
    }

    @Override
    public Map<String, Long> getCodeIdMap(List<CodexJiuzt> codex) {
        List<String> codes = codex.stream().map(CodexJiuzt::getCode).collect(Collectors.toList());

        QueryWrapper<CodexJiuzt> codexJiuztQueryWrapper = new QueryWrapper<>();
        codexJiuztQueryWrapper.in("code", codes);
        List<CodexJiuzt> jiuztList = this.list(codexJiuztQueryWrapper);

        return jiuztList.stream().collect(Collectors.toMap(CodexJiuzt::getCode, CodexJiuzt::getId));
    }

    @Override
    public List<CodexJiuzt> listByCodes(List<String> codes) {
        if (codes == null || codes.size() == 0) {
            return new ArrayList<>();
        }
        QueryWrapper<CodexJiuzt> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("code", codes);
        return this.list(queryWrapper);
    }

    @Override
    public void addCodex(List<CodexJiuzt> list) {
        if (list == null || list.size() == 0) {
            return;
        }
        for (CodexJiuzt codexJiuzt : list) {
            codexBaseService.save(codexJiuzt);
            codexJiuzt.setBaseId(codexJiuzt.getId());
            codexJiuzt.setId(null);
            codexJiuzt.setIsUpload(false);
            this.save(codexJiuzt);
        }
    }

    @Override
    public void updateCodex(List<CodexJiuzt> list) {
        if (list == null || list.size() == 0) {
            return;
        }
        for (CodexJiuzt codexJiuzt : list) {
            this.updateById(codexJiuzt);
            CodexJiuzt old = this.getById(codexJiuzt.getId());
            codexJiuzt.setBaseId(old.getBaseId());
            this.codexBaseService.updateByBaseId(codexJiuzt);
        }
    }

    @Override
    public List<CodexJiuzt> getAllInfoUnUpload() {
        return this.getBaseMapper().getAllInfoUnUpload();
    }

}
