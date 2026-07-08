package com.zeroy.huamei.hospital.pharmacy.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacySub;
import com.zeroy.huamei.hospital.pharmacy.excel.PharmacySubExcel;
import com.zeroy.huamei.hospital.pharmacy.mapper.PharmacySubMapper;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacySubService;
import lombok.RequiredArgsConstructor;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Service
@DS("hmService")
@RequiredArgsConstructor
public class PharmacySubServiceImpl extends ServiceImpl<PharmacySubMapper, PharmacySub> implements IPharmacySubService {

    @Override
    public Result<?> importPharmacySub(MultipartFile file, Long pharmacyId) {
        if (file.isEmpty()) {
            return Result.error("文件为空，请重新上传！");
        }
        InputStream inputstream;
        List<PharmacySub> subList = new ArrayList<>();
        try {
            inputstream = file.getInputStream();
            List<PharmacySubExcel> excelList = ExcelImportUtil.importExcel(inputstream, PharmacySubExcel.class, new ImportParams());
            for (PharmacySubExcel pharmacySubExcel : excelList) {
                subList.add(new PharmacySub(pharmacySubExcel, pharmacyId));
            }
            this.remove(
                    new LambdaQueryWrapper<PharmacySub>()
                            .eq(PharmacySub::getPharmacyId, pharmacyId)
            );
            this.saveBatch(subList);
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
        return Result.OK("上传成功" + subList.size() + "家子药店");
    }

    @Override
    public ModelAndView exportPharmacySub(Long pharmacyId) throws Exception {
        List<PharmacySub> exportList = this.list(
                new LambdaQueryWrapper<PharmacySub>()
                        .eq(PharmacySub::getPharmacyId, pharmacyId)
        );
        if (exportList.size() == 0) {
            throw new Exception("无可用子药房目录");
        }
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "子药房");
        mv.addObject(NormalExcelConstants.CLASS, PharmacySub.class);
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        ExportParams exportParams = new ExportParams("子药房报表", "导出人:" + sysUser.getRealname(), "子药房");
        mv.addObject(NormalExcelConstants.PARAMS, exportParams);
        mv.addObject(NormalExcelConstants.DATA_LIST, exportList);
        return mv;
    }
}
