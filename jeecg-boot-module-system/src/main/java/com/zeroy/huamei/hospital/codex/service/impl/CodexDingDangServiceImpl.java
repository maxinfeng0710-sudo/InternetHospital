package com.zeroy.huamei.hospital.codex.service.impl;

import cn.hutool.core.io.FileUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.dto.*;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.resp.*;
import com.zeroy.huamei.hospital.codex.entity.*;
import com.zeroy.huamei.hospital.codex.mapper.CodexDingDangMapper;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import com.zeroy.huamei.hospital.codex.service.*;
import com.zeroy.huamei.hospital.doctor.util.PDFUtil;
import com.zeroy.huamei.hospital.order.entity.HuameiOrder;
import com.zeroy.huamei.hospital.order.mapper.HuameiOrderMapper;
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
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.ShopBaseProductListQueryResponse;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.ShopProductListQueryResponse;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.CAClient;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.dto.ResponseDTO;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.dto.SealSignParamDTO;
import com.zeroy.huamei.hospital.thirdParty.Channel;
import com.zeroy.huamei.hospital.zeroyTelephoneMaintenance.service.ITelephoneMaintenanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: 叮当药品信息表
 * @Author: qyw
 * @Date: 2026-03-16
 */
@Service
@DS("hmService")
@RequiredArgsConstructor
@Slf4j
public class CodexDingDangServiceImpl extends ServiceImpl<CodexDingDangMapper, CodexDingDang> implements ICodexDingDangService {

    private final ICodexBaseService codexBaseService;
    private final ICodexBaseFileService codexBaseFileService;
    private final IBusinessSystemClient businessSystemClient;
    private final IQuoteInterrogationService quoteInterrogationService;
    private final IChinesePrescriptionItemService chinesePrescriptionItemService;
    private final IWesternPrescriptionItemService westernPrescriptionItemService;
    private final IPrescriptionService prescriptionService;
    private final HuameiOrderMapper huameiOrderMapper;
    private final ITelephoneMaintenanceService telephoneMaintenanceService;
    private final CAClient caClient;
    private final IPharmacyChannelConfigService pharmacyChannelConfigService;

    @Override
    public IPage<CodexDingDang> queryPageList(CodexQuery codexQuery) {
        IPage<CodexDingDang> page = new Page<>(codexQuery.getPageNo(), codexQuery.getPageSize());
        IPage<CodexDingDang> result = this.getBaseMapper().queryPageList(codexQuery, page);
        if (result.getRecords().size() == 0) {
            return result;
        }
        List<CodexBaseFile> files = codexBaseFileService.listByBaseIds(page.getRecords().stream().map(CodexDingDang::getBaseId).collect(Collectors.toList()));
        for (CodexDingDang record : result.getRecords()) {
            record.setFiles(files.stream().filter(a->a.getBaseId().equals(record.getBaseId())).map(CodexBaseFile::getFilePath).collect(Collectors.toList()));
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void importPharmaceuticals(List<ShopBaseProductListQueryResponse.ProductInfo> rows,Integer menuId,List<ShopProductListQueryResponse.ProductInfo> productInfos,Long shopId) {
        List<CodexBase> baseSaveList = new ArrayList<>();;
        List<CodexDingDang> jingDongSaveList = new ArrayList<>();;
        List<CodexBase> baseUpdateList = new ArrayList<>();;
        List<CodexDingDang> DingDangs = new ArrayList<>();;
        for (ShopBaseProductListQueryResponse.ProductInfo productInfo : rows) {
            productInfo.setShopProductListQueryResponses(productInfos);
            CodexDingDang CodexDingDang = new CodexDingDang(productInfo,shopId);
            CodexDingDang old = this.getByCodeAndMenuId(CodexDingDang.getCode());
            ShopProductListQueryResponse.ProductInfo matchProduct = getProductBySkuId(productInfos, productInfo.getSkuId());
            if (old == null) {
                CodexBase base = new CodexBase(productInfo,matchProduct);
                base.setEachDose(CodexDingDang.getEachDose());
                baseSaveList.add(base);
                CodexDingDang.setBaseId(base.getId());
                jingDongSaveList.add(CodexDingDang);
            } else {
                CodexBase base = new CodexBase(productInfo,matchProduct);
                base.setCreateTime(old.getCreateTime());
                base.setUpdateTime(new Date());
                base.setId(old.getBaseId());
                base.setEachDose(CodexDingDang.getEachDose());
                baseUpdateList.add(base);
                CodexDingDang.setBaseId(base.getId());
                CodexDingDang.setId(old.getId());
                DingDangs.add(CodexDingDang);
            }
        }
        if (baseSaveList.size() > 0) {
            this.codexBaseService.saveBatch(baseSaveList);
            this.getBaseMapper().saveDingDangList(jingDongSaveList);
        }
        if (baseUpdateList.size() > 0) {
            this.codexBaseService.updateBatchById(baseUpdateList);
            this.updateBatchById(DingDangs);
        }
        for (ShopBaseProductListQueryResponse.ProductInfo productInfo : rows) {
            CodexDingDang codex = this.getByCodeAndMenuId(String.valueOf(productInfo.getSkuId()));
            ShopProductListQueryResponse.ProductInfo matchProduct = getProductBySkuId(productInfos, productInfo.getSkuId());
            List<String> file = matchProduct.getBigImgUrls();
            codex.setFiles(file);
            codexBaseFileService.updateFile(codex);
        }
    }

    public ShopProductListQueryResponse.ProductInfo getProductBySkuId(
            List<ShopProductListQueryResponse.ProductInfo> productInfos,
            Long skuId
    ) {
        // 空列表直接返回null
        if (productInfos == null || productInfos.isEmpty() || skuId == null) {
            return null;
        }

        // 根据 skuId 匹配第一条数据
        return productInfos.stream()
                .filter(Objects::nonNull) // 过滤null商品
                .filter(p -> skuId.equals(p.getSkuId())) // skuId 精确匹配
                .findFirst() // 取第一条
                .orElse(null); // 找不到返回null
    }

    private CodexDingDang getByCodeAndMenuId(String code) {
        return this.getBaseMapper().getByCode(code);
    }

    @Override
    public List<CodexDingDang> getAllInfoUnUpload() {
        return this.getBaseMapper().getAllInfoUnUpload();
    }

    @Override
    public CodexDingDang getAllInfoById(Long codexId) {
        return this.getBaseMapper().getAllInfoById(codexId);
    }
    @Override
    public CodexDingDang getAllInfoById(String codexId) {
        return this.getBaseMapper().getAllInfoById(codexId);
    }

    @Override
    public CodexDingDang getByCodeAndMenuIdInformation(String code) {
        return this.getBaseMapper().getByCodeAndMenuIdInformation(code);
    }


    @Override
    public void prescriptionPayNotify(String outTradeNo) {
        HuameiOrder order = huameiOrderMapper.selectById(outTradeNo);
        order.setStatus(ConstantUtil.PRESCRIPTION_ORDER_STATUS_PAID);
        order.setPayTime(new Date());
        huameiOrderMapper.updateById(order);
        telephoneMaintenanceService.notice("YFJHTCYF");
        // 修改处方表状态
        Prescription prescription = prescriptionService.getById(order.getPrescriptionId());
        prescription.setOrderStatus(ConstantUtil.PRESCRIPTION_ORDER_STATUS_PAID);
        prescription.setUpdateTime(new Date());
        log.info("叮当确认订单接口");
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