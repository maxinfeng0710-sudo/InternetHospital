package com.zeroy.huamei.hospital.codex.service.impl;

import cn.hutool.core.io.FileUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.hospital.api.yifeng.dto.PharmacyDataDTO;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.codex.entity.CodexBaseFile;
import com.zeroy.huamei.hospital.codex.entity.CodexYf;
import com.zeroy.huamei.hospital.codex.excel.CodexYfExcel;
import com.zeroy.huamei.hospital.codex.mapper.CodexYfMapper;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseFileService;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseService;
import com.zeroy.huamei.hospital.codex.service.ICodexYfService;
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
import com.zeroy.huamei.hospital.rpc.yifeng.YfClient;
import com.zeroy.huamei.hospital.thirdParty.Channel;
import com.zeroy.huamei.hospital.thirdParty.yifeng.service.YfShopService;
import com.zeroy.huamei.hospital.zeroyTelephoneMaintenance.service.ITelephoneMaintenanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Description: 益丰药品信息表
 * @Author: qyw
 * @Date: 2024-11-11
 */
@Service
@DS("hmService")
@RequiredArgsConstructor
@Slf4j
public class CodexYfServiceImpl extends ServiceImpl<CodexYfMapper, CodexYf> implements ICodexYfService {

    private final ICodexBaseService codexBaseService;
    private final ICodexBaseFileService codexBaseFileService;
    private final YfShopService yfShopService;
    private final IBusinessSystemClient businessSystemClient;
    private final IQuoteInterrogationService quoteInterrogationService;
    private final IChinesePrescriptionItemService chinesePrescriptionItemService;
    private final IWesternPrescriptionItemService westernPrescriptionItemService;
    private final IPrescriptionService prescriptionService;
    private final HuameiOrderServiceImpl huameiOrderService;
    private final ITelephoneMaintenanceService telephoneMaintenanceService;
    private final YfClient yfClient;
    private final CAClient caClient;
    private final IPharmacyChannelConfigService pharmacyChannelConfigService;

    //管理后台查询
    @Override
    public IPage<CodexYf> queryPageYfList(CodexQuery codexQuery) {
        IPage<CodexYf> page = new Page<>(codexQuery.getPageNo(), codexQuery.getPageSize());
        IPage<CodexYf>  result = this.getBaseMapper().queryPageList(codexQuery, page);
        if (result.getRecords().size() == 0) {
            return result;
        }
        List<CodexBaseFile> files = codexBaseFileService.listByBaseIds(page.getRecords().stream().map(CodexYf::getBaseId).collect(Collectors.toList()));
        for (CodexYf record : result.getRecords()) {
            record.setFiles(files.stream().filter(a->a.getBaseId().equals(record.getBaseId())).map(CodexBaseFile::getFilePath).collect(Collectors.toList()));
        }
        return result;
    }

    @Override
    public IPage<CodexYf> queryPageList(CodexQuery codexQuery) throws IOException {
        IPage<CodexYf> page = new Page<>(codexQuery.getPageNo(), 20);
        IPage<CodexYf>  result = this.getBaseMapper().queryPageList(codexQuery, page);
        if (result.getRecords().size() == 0) {
            return result;
        }
        //远程调用益丰-药品价格信息
        List<String> codeList =  result.getRecords().stream()
                .map(CodexYf::getCode)
                .collect(Collectors.toList());
        List<PharmacyDataDTO> pharmacyDataDTOS = yfClient.fetchPharmacyData(codexQuery.getMerchantId(), codeList);
        // 过滤本地数据，只保留与远程数据匹配的记录，并更新价格字段
        List<CodexYf> filteredRecords = result.getRecords().stream()
                .filter(record -> pharmacyDataDTOS.stream()
                        .anyMatch(dto -> dto.getCode().equals(record.getCode())))
                .peek(record -> {
                    // 找到对应的 PharmacyDataDTO
                    PharmacyDataDTO matchingDto = pharmacyDataDTOS.stream()
                            .filter(dto -> dto.getCode().equals(record.getCode()))
                            .findFirst()
                            .orElse(null);
                    if (matchingDto != null) {
                        record.setPrice(new BigDecimal(matchingDto.getPrice()));
                        record.setStock(new BigDecimal(matchingDto.getStock()));
                    }
                })
                .collect(Collectors.toList());
        result.setRecords(filteredRecords);
        if (filteredRecords.size() == 0) {
            return result;
        }
        List<CodexBaseFile> files = codexBaseFileService.listByBaseIds(page.getRecords().stream().map(CodexYf::getBaseId).collect(Collectors.toList()));
        for (CodexYf record : result.getRecords()) {
            record.setFiles(files.stream().filter(a->a.getBaseId().equals(record.getBaseId())).map(CodexBaseFile::getFilePath).collect(Collectors.toList()));
        }
        return result;
    }

    @Override
    public Result<?> importExcel(MultipartFile file, Integer menuId) {
        if (file.isEmpty()) {
            return Result.error("文件为空，请重新上传！");
        }
        InputStream inputstream;
        List<CodexBase> baseSaveList = new ArrayList<>();
        List<CodexYf> yfSaveList = new ArrayList<>();
        List<CodexBase> baseUpdateList = new ArrayList<>();
        List<CodexYf> yfUpdateList = new ArrayList<>();
        List<CodexBaseFile> codexBaseSaveFiles = new ArrayList<>();
        List<CodexBaseFile> codexBaseUpdateFiles = new ArrayList<>();
        try {
            inputstream = file.getInputStream();
            List<CodexYfExcel> excelList = ExcelImportUtil.importExcel(inputstream, CodexYfExcel.class, new ImportParams());
            for (CodexYfExcel codexRenzExcel : excelList) {
                if (!codexRenzExcel.existAllInfo()) {
                    continue;
                }
                log.info("code:{}",codexRenzExcel.getCode());
                CodexYf codexYf = new CodexYf(codexRenzExcel);
                CodexYf old = this.getByCodeAndMenuId(codexYf.getCode());
                if (old == null) {
                    CodexBase base = new CodexBase(codexRenzExcel);
                    baseSaveList.add(base);
                    codexYf.setBaseId(base.getId());
                    yfSaveList.add(codexYf);
                    String url = codexRenzExcel.getUrl();
                    String[] urls = url.split(",");
                    for (String singleUrl : urls) {
                        CodexBaseFile codexBaseFile = new CodexBaseFile(codexYf.getBaseId(), singleUrl, CodexBaseFile.TYPE_TITLE);
                        codexBaseSaveFiles.add(codexBaseFile);
                    }
                } else {
                    CodexBase base = new CodexBase(codexRenzExcel);
                    base.setCreateTime(old.getCreateTime());
                    base.setUpdateTime(new Date());
                    base.setId(old.getBaseId());
                    baseUpdateList.add(base);
                    codexYf.setBaseId(base.getId());
                    codexYf.setId(old.getId());
                    yfUpdateList.add(codexYf);
                    codexBaseFileService.removeFile(codexYf.getBaseId());
                    String url = codexRenzExcel.getUrl();
                    String[] urls = url.split(",");
                    for (String singleUrl : urls) {
                        CodexBaseFile codexBaseFile = new CodexBaseFile(codexYf.getBaseId(), singleUrl, CodexBaseFile.TYPE_TITLE);
                        codexBaseSaveFiles.add(codexBaseFile);
                    }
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
            this.getBaseMapper().saveYfList(yfSaveList);
            this.codexBaseFileService.saveBatch(codexBaseSaveFiles);
        }
        if (baseUpdateList.size() > 0) {
            this.codexBaseService.updateBatchById(baseUpdateList);
            this.updateBatchById(yfUpdateList);
            this.codexBaseFileService.updateBatchById(codexBaseUpdateFiles);
        }
        log.info("文件导入成功！数据行数：" + (baseSaveList.size() + baseUpdateList.size()));
        return Result.ok("文件导入成功！");
    }

    private CodexYf getByCodeAndMenuId(String code) {
        return this.getBaseMapper().getByCodeAndMenuId(code);
    }

    @Override
    public List<CodexYf> getAllInfoUnUpload() {
        return this.getBaseMapper().getAllInfoUnUpload();
    }

    @Override
    public CodexYf getAllInfoById(Long codexId) {
        return this.getBaseMapper().getAllInfoById(codexId);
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
        log.info("益丰确认订单接口");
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
