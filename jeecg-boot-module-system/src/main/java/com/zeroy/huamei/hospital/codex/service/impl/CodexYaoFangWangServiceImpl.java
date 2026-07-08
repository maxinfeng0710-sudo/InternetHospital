package com.zeroy.huamei.hospital.codex.service.impl;

import cn.hutool.core.io.FileUtil;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.dto.*;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.resp.*;
import com.zeroy.huamei.hospital.codex.entity.*;
import com.zeroy.huamei.hospital.codex.excel.CodexUpdateExcel;
import com.zeroy.huamei.hospital.codex.mapper.CodexYaoFangWangMapper;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import com.zeroy.huamei.hospital.codex.service.*;
import com.zeroy.huamei.hospital.doctor.util.PDFUtil;
import com.zeroy.huamei.hospital.order.entity.HuameiOrder;
import com.zeroy.huamei.hospital.order.service.HuameiOrderServiceImpl;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyChannelConfigService;
import com.zeroy.huamei.hospital.prescription.entity.ChinesePrescriptionItem;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import com.zeroy.huamei.hospital.prescription.entity.WesternPrescriptionItem;
import com.zeroy.huamei.hospital.prescription.service.IChinesePrescriptionItemService;
import com.zeroy.huamei.hospital.prescription.service.IPrescriptionService;
import com.zeroy.huamei.hospital.prescription.service.IWesternPrescriptionItemService;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationService;
import com.zeroy.huamei.hospital.rpc.business.dto.ZhongYouCallBackDTO;
import com.zeroy.huamei.hospital.rpc.business.service.IBusinessSystemClient;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.CAClient;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.dto.ResponseDTO;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.dto.SealSignParamDTO;
import com.zeroy.huamei.hospital.thirdParty.Channel;
import com.zeroy.huamei.hospital.zeroyTelephoneMaintenance.service.ITelephoneMaintenanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: 药房网药品信息表
 * @Author: qyw
 * @Date: 2026-03-16
 */
@Service
@DS("hmService")
@RequiredArgsConstructor
@Slf4j
public class CodexYaoFangWangServiceImpl extends ServiceImpl<CodexYaoFangWangMapper, CodexYaoFangWang> implements ICodexYaoFangWangService {

    private final ICodexBaseService codexBaseService;
    private final ICodexBaseFileService codexBaseFileService;
    private final IBusinessSystemClient businessSystemClient;
    private final IQuoteInterrogationService quoteInterrogationService;
    private final IChinesePrescriptionItemService chinesePrescriptionItemService;
    private final IWesternPrescriptionItemService westernPrescriptionItemService;
    private final IPrescriptionService prescriptionService;
    private final HuameiOrderServiceImpl huameiOrderService;
    private final ITelephoneMaintenanceService telephoneMaintenanceService;
    private final CAClient caClient;
    private final IPharmacyChannelConfigService pharmacyChannelConfigService;

    @Value("${yaofangwang.menuId}")
    private Integer menuId = 73;

    @Override
    public IPage<CodexYaoFangWang> queryPageList(CodexQuery codexQuery) {
        IPage<CodexYaoFangWang> page = new Page<>(codexQuery.getPageNo(), codexQuery.getPageSize());
        IPage<CodexYaoFangWang> result = this.getBaseMapper().queryPageList(codexQuery, page);
        if (result.getRecords().size() == 0) {
            return result;
        }
        List<CodexBaseFile> files = codexBaseFileService.listByBaseIds(page.getRecords().stream().map(CodexYaoFangWang::getBaseId).collect(Collectors.toList()));
        for (CodexYaoFangWang record : result.getRecords()) {
            record.setFiles(files.stream().filter(a->a.getBaseId().equals(record.getBaseId())).map(CodexBaseFile::getFilePath).collect(Collectors.toList()));
        }
        return result;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void importPharmaceuticals(List<YaoFangWangPharmaceuticalsDTO> yaoFangWangPharmaceuticalsDTOS) {
        List<CodexBase> baseSaveList = new ArrayList<>();;
        List<CodexYaoFangWang> jingDongSaveList = new ArrayList<>();;
        List<CodexBase> baseUpdateList = new ArrayList<>();;
        List<CodexYaoFangWang> yaoFangWangs = new ArrayList<>();;
        for (YaoFangWangPharmaceuticalsDTO yaoFangWangPharmaceuticalsDTO : yaoFangWangPharmaceuticalsDTOS) {
            CodexYaoFangWang CodexYaoFangWang = new CodexYaoFangWang(yaoFangWangPharmaceuticalsDTO);
            CodexYaoFangWang old = this.getByCodeAndMenuId(CodexYaoFangWang.getCode(), menuId);
            if (old == null) {
                CodexBase base = new CodexBase(yaoFangWangPharmaceuticalsDTO);
                base.setMenuId(menuId);
                base.setEachDose(CodexYaoFangWang.getEachDose());
                baseSaveList.add(base);
                CodexYaoFangWang.setBaseId(base.getId());
                jingDongSaveList.add(CodexYaoFangWang);
            } else {
                CodexBase base = new CodexBase(yaoFangWangPharmaceuticalsDTO);
                base.setCreateTime(old.getCreateTime());
                base.setUpdateTime(new Date());
                base.setId(old.getBaseId());
                base.setMenuId(old.getMenuId());
                base.setEachDose(CodexYaoFangWang.getEachDose());
                baseUpdateList.add(base);
                CodexYaoFangWang.setBaseId(base.getId());
                CodexYaoFangWang.setId(old.getId());
                yaoFangWangs.add(CodexYaoFangWang);
            }
        }
        if (baseSaveList.size() > 0) {
            this.codexBaseService.saveBatch(baseSaveList);
            this.getBaseMapper().saveYaoFangWangList(jingDongSaveList);
        }
        if (baseUpdateList.size() > 0) {
            this.codexBaseService.updateBatchById(baseUpdateList);
            this.updateBatchById(yaoFangWangs);
        }
        for (YaoFangWangPharmaceuticalsDTO yaoFangWangPharmaceuticalsDTO : yaoFangWangPharmaceuticalsDTOS) {
            CodexYaoFangWang codex = this.getByCodeAndMenuId(yaoFangWangPharmaceuticalsDTO.getCode(), menuId);
            List<String> p = new ArrayList<>();
            p.add(yaoFangWangPharmaceuticalsDTO.getPicture());
            codex.setFiles(p);
            codexBaseFileService.updateFile(codex);
        }
    }

    private CodexYaoFangWang getByCodeAndMenuId(String code, Integer menuId) {
        return this.getBaseMapper().getByCodeAndMenuId(code, menuId);
    }

    @Override
    public List<CodexYaoFangWang> getAllInfoUnUpload() {
        return this.getBaseMapper().getAllInfoUnUpload();
    }

    @Override
    public CodexYaoFangWang getAllInfoById(Long codexId) {
        return this.getBaseMapper().getAllInfoById(codexId);
    }

    @Override
    public CodexYaoFangWang getAllInfoById(String codexId) {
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
                List<CodexYaoFangWang> list = this.list(new LambdaQueryWrapper<CodexYaoFangWang>().eq(CodexYaoFangWang::getCode, updateExcel.getCode()));
                if(list.size() == 0 ){
                    continue;
                }
                List<CodexBase> codexBases = codexBaseService.list(new LambdaQueryWrapper<CodexBase>().eq(CodexBase::getMenuId, menuId).in(CodexBase::getId, list.stream().map(CodexYaoFangWang::getBaseId).collect(Collectors.toList())));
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
    public void interviewData(String dto) {

        List<YaoFangWangPharmaceuticalsDTO> yaoFangWangPharmaceuticalsDTOS =
                JSONObject.parseObject(dto, new TypeReference<List<YaoFangWangPharmaceuticalsDTO>>() {});

        if (yaoFangWangPharmaceuticalsDTOS != null && !yaoFangWangPharmaceuticalsDTOS.isEmpty()) {
            this.importPharmaceuticals(yaoFangWangPharmaceuticalsDTOS);
        } else {
           log.info("解析后的药品数据为空，无需导入");
        }
    }

    @Override
    public void prescriptionPayNotify(String outTradeNo) {
        HuameiOrder order = huameiOrderService.getThirdPartyId(outTradeNo);
        order.setStatus(ConstantUtil.PRESCRIPTION_ORDER_STATUS_PAID);
        order.setPayTime(new Date());
        order.setTransactionNo(outTradeNo);
        huameiOrderService.updateById(order);
        telephoneMaintenanceService.notice("YFJHTCYF");
        // 修改处方表状态
        Prescription prescription = prescriptionService.getById(order.getPrescriptionId());
        prescription.setOrderStatus(ConstantUtil.PRESCRIPTION_ORDER_STATUS_PAID);
        prescription.setUpdateTime(new Date());
        log.info("药房网确认订单接口");
        // 默认配置成配货中状态
        prescription.setExpressStatus(ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_WAITING);
        //问诊明细
        QuoteInterrogation interrogation = quoteInterrogationService.getById(prescription.getInterrogationId());

        // 1.加盖公章
        try {
            SealSignParamDTO param = new SealSignParamDTO("Rp:");
            String documentNo = prescription.getId().toString() + System.currentTimeMillis();
            param.getSeal().setDocument_no(documentNo);
            param.getSeal().setPdf(PDFUtil.fileToBase64Zos(prescription.getPdfPath()));
            ResponseDTO response = caClient.sealSign(param);
            String filaName = FileUtil.getName(prescription.getPdfPath());
            String path = PDFUtil.base64StringToPdfZos(response.getPdf(), filaName);
            prescription.setPdfPath(path);
            prescription.setCaPdfFileUrl(path);
            SealSignParamDTO paramRepeat = new SealSignParamDTO("Rp:","paramRepeat");
            paramRepeat.getSeal().setDocument_no(documentNo);
            paramRepeat.getSeal().setPdf(PDFUtil.fileToBase64Zos(prescription.getPdfPath()));
            ResponseDTO responseShiYong = caClient.sealSignShiYong(paramRepeat);
            String pathShiYong = PDFUtil.base64StringToPdfZos(responseShiYong.getPdf(), filaName);
            prescription.setPdfPath(pathShiYong);
            prescription.setCaPdfFileUrl(pathShiYong);
        } catch (Exception e) {
            log.info("调用CA失败");
        } finally {
            log.info("调用之后成功失败都继续操作");
        }
        prescriptionService.updateById(prescription);
        if (Channel.ZHONG_YOU.equals(interrogation.getSource())) {
            List<CodexBase> codexBaseList = new ArrayList<>();
            if (prescription.getRecipeType() == Prescription.RECIPE_TYPE_CHINESE) {
                List<ChinesePrescriptionItem> items = chinesePrescriptionItemService.listByPrescriptionId(prescription.getId());
                codexBaseList = codexBaseService.listByIds(items.stream().map(ChinesePrescriptionItem::getCodexId).collect(Collectors.toList()));
            } else if (prescription.getRecipeType() == Prescription.RECIPE_TYPE_WESTERN) {
                List<WesternPrescriptionItem> items = westernPrescriptionItemService.listByPrescriptionId(prescription.getId());
                codexBaseList = codexBaseService.listByIds(items.stream().map(WesternPrescriptionItem::getCodexId).collect(Collectors.toList()));
            }
            // 回调接口
            ZhongYouCallBackDTO callBackDTO = new ZhongYouCallBackDTO(interrogation, order, codexBaseList, null);
            businessSystemClient.zhongYouCallBack(callBackDTO, interrogation.getId());
        } else if (Channel.BIZ_SYS_OUTPATIENT_INSURANCE.equals(interrogation.getSource())) {
            businessSystemClient.useReimbursement(order.getDiscountId());
        } else if (Channel.BIZ_SYS_OUTPATIENT_INSURANCE_SHOP.equals(interrogation.getSource())) {
            businessSystemClient.useReimbursement(order.getDiscountId());
        } else if (Channel.CHE_ZHU_PU_ZI.equals(interrogation.getSource())) {
            businessSystemClient.useReimbursement(order.getDiscountId());
        } else if (Channel.BIZ_SYS_GONG_YIN_AN_SHENG.equals(interrogation.getSource())) {
            // 回调工银
            businessSystemClient.gongYinAnSheng(interrogation.getThirdPartyId(), prescription);
        } else if (pharmacyChannelConfigService.getByChannelBoolean(interrogation.getSource())
        ) {
            businessSystemClient.useReimbursement(order.getDiscountId());
        }
    }
}
