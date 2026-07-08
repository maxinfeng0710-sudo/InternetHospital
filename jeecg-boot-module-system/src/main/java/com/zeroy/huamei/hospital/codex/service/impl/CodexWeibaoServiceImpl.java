package com.zeroy.huamei.hospital.codex.service.impl;

import cn.hutool.core.io.FileUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.hospital.address.entity.PersonAddress;
import com.zeroy.huamei.hospital.address.service.IPersonAddressService;
import com.zeroy.huamei.hospital.api.weiBao.dto.DeliverySyncDTO;
import com.zeroy.huamei.hospital.api.weiBao.dto.DeliveryTraceDTO;
import com.zeroy.huamei.hospital.api.weiBao.dto.PayNotifyDTO;
import com.zeroy.huamei.hospital.api.weiBao.dto.sub.OrderPackageDTO;
import com.zeroy.huamei.hospital.api.weiBao.dto.sub.OrderPackageDetailDTO;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.codex.entity.CodexBaseFile;
import com.zeroy.huamei.hospital.codex.entity.CodexWeibao;
import com.zeroy.huamei.hospital.codex.mapper.CodexWeibaoMapper;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseFileService;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseService;
import com.zeroy.huamei.hospital.codex.service.ICodexWeibaoService;
import com.zeroy.huamei.hospital.doctor.util.PDFUtil;
import com.zeroy.huamei.hospital.express.entity.HuameiExpress;
import com.zeroy.huamei.hospital.express.service.HuameiExpressServiceImpl;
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
import com.zeroy.huamei.hospital.rpc.business.dto.yaoAnKang.YaoAnKangOrderStatusDTO;
import com.zeroy.huamei.hospital.rpc.business.service.IBusinessSystemClient;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.CAClient;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.dto.ResponseDTO;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.dto.SealSignParamDTO;
import com.zeroy.huamei.hospital.rpc.webao.WeiBaoClient;
import com.zeroy.huamei.hospital.rpc.webao.dto.req.WeiBaoCreateOrderDTO;
import com.zeroy.huamei.hospital.rpc.webao.dto.resp.WeiBaoCreateOrderRespDTO;
import com.zeroy.huamei.hospital.rpc.webao.dto.sub.DeliveryAddressDTO;
import com.zeroy.huamei.hospital.thirdParty.Channel;
import com.zeroy.huamei.hospital.thirdParty.weibao.entity.WeibaoExpress;
import com.zeroy.huamei.hospital.thirdParty.weibao.entity.WeibaoExpressDetail;
import com.zeroy.huamei.hospital.thirdParty.weibao.entity.WeibaoExpressPackage;
import com.zeroy.huamei.hospital.thirdParty.weibao.entity.WeibaoOrder;
import com.zeroy.huamei.hospital.thirdParty.weibao.service.IWeibaoExpressDetailService;
import com.zeroy.huamei.hospital.thirdParty.weibao.service.IWeibaoExpressPackageService;
import com.zeroy.huamei.hospital.thirdParty.weibao.service.IWeibaoExpressService;
import com.zeroy.huamei.hospital.thirdParty.weibao.service.IWeibaoOrderService;
import com.zeroy.huamei.hospital.zeroyTelephoneMaintenance.service.ITelephoneMaintenanceService;
import com.zeroy.huamei.shop.entity.OrderAddress;
import com.zeroy.huamei.shop.entity.OrderGoods;
import com.zeroy.huamei.shop.entity.ShopOrder;
import com.zeroy.huamei.shop.mapper.ShopOrderMapper;
import com.zeroy.huamei.shop.service.IOrderAddressService;
import com.zeroy.huamei.shop.service.IOrderGoodsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

/**
 * @Description: 微保药品信息表
 * @Author: lty
 * @Date: 2024-01-22
 */
@Service
@DS("hmService")
@RequiredArgsConstructor
@Slf4j
public class CodexWeibaoServiceImpl extends ServiceImpl<CodexWeibaoMapper, CodexWeibao> implements ICodexWeibaoService {

    private final IPersonAddressService personAddressService;
    private final IWeibaoOrderService weibaoOrderService;
    private final IWeibaoExpressService weibaoExpressService;
    private final IWeibaoExpressPackageService weibaoExpressPackageService;
    private final IWeibaoExpressDetailService weibaoExpressDetailService;
    private final ICodexBaseService codexBaseService;
    private final ICodexBaseFileService codexBaseFileService;
    private final HuameiOrderServiceImpl huameiOrderService;
    private final IPrescriptionService prescriptionService;
    private final IQuoteInterrogationService quoteInterrogationService;
    private final IBusinessSystemClient businessSystemClient;
    private final WeiBaoClient weiBaoClient;
    private final IWesternPrescriptionItemService westernPrescriptionItemService;
    private final IChinesePrescriptionItemService chinesePrescriptionItemService;
    private final ShopOrderMapper shopOrderMapper;
    private final IOrderGoodsService orderGoodsService;
    private final IOrderAddressService orderAddressService;
    private final ITelephoneMaintenanceService telephoneMaintenanceService;
    private final HuameiExpressServiceImpl huameiExpressService;
    private final CAClient caClient;
    private final IPharmacyChannelConfigService pharmacyChannelConfigService;

    @Override
    public IPage<CodexWeibao> queryPageList(CodexQuery codexQuery) {
        IPage<CodexWeibao> page = new Page<>(codexQuery.getPageNo(), codexQuery.getPageSize());
        IPage<CodexWeibao> result = this.getBaseMapper().queryPageList(codexQuery, page);
        if (result.getRecords().size() == 0) {
            return result;
        }
        List<CodexBaseFile> files = codexBaseFileService.listByBaseIds(result.getRecords().stream().map(CodexWeibao::getBaseId).collect(Collectors.toList()));

        for (CodexWeibao record : result.getRecords()) {
            record.setListIcon(
                    files.stream()
                            .filter(
                                    a -> a.getBaseId().equals(record.getBaseId())
                                            && a.getType() == CodexBaseFile.TYPE_TITLE
                            )
                            .map(CodexBaseFile::getFilePath)
                            .collect(Collectors.joining(","))
            );
            record.setImages(
                    files.stream()
                            .filter(
                                    a -> a.getBaseId().equals(record.getBaseId())
                                            && a.getType() == CodexBaseFile.TYPE_DETAIL
                            )
                            .map(CodexBaseFile::getFilePath)
                            .collect(Collectors.joining(","))
            );
            record.setMerchantIcon(
                    files.stream()
                            .filter(
                                    a -> a.getBaseId().equals(record.getBaseId())
                                            && a.getType() == CodexBaseFile.TYPE_SHOP
                            )
                            .map(CodexBaseFile::getFilePath)
                            .collect(Collectors.joining(","))
            );
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(CodexWeibao codex) {
        CodexBase base = new CodexBase(codex);
        base.setCreateTime(new Date());
        base.setId(UUID.randomUUID().getLeastSignificantBits() & Long.MAX_VALUE);
        codexBaseService.save(base);
        codex.setBaseId(base.getId());
        this.save(codex);

        String[] titleImages = codex.getListIcon().split(",");
        for (String image : titleImages) {
            CodexBaseFile img = new CodexBaseFile();
            img.setFilePath(image);
            img.setType(CodexBaseFile.TYPE_TITLE);
            img.setBaseId(base.getId());
            codexBaseFileService.save(img);
        }
        String[] images = codex.getImages().split(",");
        for (String image : images) {
            CodexBaseFile img = new CodexBaseFile();
            img.setFilePath(image);
            img.setType(CodexBaseFile.TYPE_DETAIL);
            img.setBaseId(base.getId());
            codexBaseFileService.save(img);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void edit(CodexWeibao codex) {
        CodexBase base = new CodexBase(codex);
        base.setUpdateTime(new Date());
        base.setIsUpload(false);
        codexBaseService.updateById(base);
        codex.setBaseId(base.getId());
        this.updateById(codex);
        codexBaseFileService.removeFile(base.getId());
        String[] titleImages = codex.getListIcon().split(",");
        for (String image : titleImages) {
            CodexBaseFile img = new CodexBaseFile();
            img.setFilePath(image);
            img.setType(CodexBaseFile.TYPE_TITLE);
            img.setBaseId(base.getId());
            codexBaseFileService.save(img);
        }
        String[] images = codex.getImages().split(",");
        for (String image : images) {
            CodexBaseFile img = new CodexBaseFile();
            img.setFilePath(image);
            img.setType(CodexBaseFile.TYPE_DETAIL);
            img.setBaseId(base.getId());
            codexBaseFileService.save(img);
        }
    }

    @Override
    public List<CodexWeibao> getAllInfoUnUpload() {
        return this.getBaseMapper().getAllInfoUnUpload();
    }

    @Override
    public void deliverySync(DeliverySyncDTO dto) {
        WeibaoOrder weibaoOrder = weibaoOrderService.getByOrderNo(dto.getOrderNo());
        if (weibaoOrder.getType() == WeibaoOrder.TYPE_PRESCRIPTION) {
            HuameiOrder huameiOrder = huameiOrderService.getById(weibaoOrder.getHuameiOrderId());
            PersonAddress address = personAddressService.getById(huameiOrder.getAddressId());

            List<WeibaoExpressPackage> packages = new ArrayList<>();
            for (OrderPackageDTO orderPackageDTO : dto.getOrderPackageList()) {
                WeibaoExpress express = new WeibaoExpress(orderPackageDTO, huameiOrder, weibaoOrder, address);
                weibaoExpressService.save(express);

                for (OrderPackageDetailDTO orderPackageDetailDTO : orderPackageDTO.getOrderPackageDetailList()) {
                    WeibaoExpressPackage pkg = new WeibaoExpressPackage(orderPackageDetailDTO, express.getId());
                    packages.add(pkg);
                }
            }
            weibaoExpressPackageService.saveBatch(packages);
        } else if (weibaoOrder.getType() == WeibaoOrder.TYPE_SHOP) {
            ShopOrder order = shopOrderMapper.selectById(weibaoOrder.getHuameiOrderId());
            OrderAddress orderAddress = orderAddressService.getByOrderId(order.getId());

            List<WeibaoExpressPackage> packages = new ArrayList<>();
            for (OrderPackageDTO orderPackageDTO : dto.getOrderPackageList()) {
                WeibaoExpress express = new WeibaoExpress(orderPackageDTO, order, weibaoOrder, orderAddress);
                weibaoExpressService.save(express);

                for (OrderPackageDetailDTO orderPackageDetailDTO : orderPackageDTO.getOrderPackageDetailList()) {
                    WeibaoExpressPackage pkg = new WeibaoExpressPackage(orderPackageDetailDTO, express.getId());
                    packages.add(pkg);
                }
            }
            weibaoExpressPackageService.saveBatch(packages);
        }
    }

    @Override
    public void deliveryTrace(DeliveryTraceDTO dto) {
        WeibaoExpressDetail detail = new WeibaoExpressDetail(dto);
        weibaoExpressDetailService.save(detail);

        WeibaoOrder weibaoOrder = weibaoOrderService.getByOrderNo(dto.getOrderNo());
        if (weibaoOrder.getType() == WeibaoOrder.TYPE_PRESCRIPTION) {
            HuameiOrder order = huameiOrderService.getById(weibaoOrder.getHuameiOrderId());
            Prescription prescription = prescriptionService.getById(order.getPrescriptionId());

            if (detail.getState() == WeibaoExpress.STATE_SEND) {
                if(ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_SEND_POST != prescription.getExpressStatus()){
                    prescription.setExpressStatus(ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_DISPENSING);
                    prescriptionService.updateById(prescription);

                    QuoteInterrogation interrogation = quoteInterrogationService.getById(prescription.getInterrogationId());
                    if (Channel.BIZ_SYS_GONG_YIN_AN_SHENG.equals(interrogation.getSource())) {
                        // 回调工银
                        businessSystemClient.gongYinAnSheng(interrogation.getThirdPartyId(), prescription);
                    }
                }else{
                    log.info("微保订单已妥投,只记录订单轨迹信息！");
                }
            } else if (detail.getState() == WeibaoExpress.STATE_FINISH) {
                prescription.setExpressStatus(ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_SEND_POST);
                prescriptionService.updateById(prescription);

                QuoteInterrogation interrogation = quoteInterrogationService.getById(prescription.getInterrogationId());
                if (Channel.BIZ_SYS_GONG_YIN_AN_SHENG.equals(interrogation.getSource())) {
                    // 回调工银
                    businessSystemClient.gongYinAnSheng(interrogation.getThirdPartyId(), prescription);
                }
            }
        } else if (weibaoOrder.getType() == WeibaoOrder.TYPE_SHOP) {
            ShopOrder order = shopOrderMapper.selectById(weibaoOrder.getHuameiOrderId());
            if (detail.getState() == WeibaoExpress.STATE_SEND) {
                // 对于已经收到妥投的订单，后续不在修改它的状态
                if (order.getDeliveryStatus() != ShopOrder.DELIVERY_STATUS_SEND_POST) {
                    order.setDeliveryStatus(ShopOrder.DELIVERY_STATUS_DISPENSING);
                }
                if (Channel.YAO_AN_KANG.equals(order.getSource())) {
                    YaoAnKangOrderStatusDTO yaoAnKangOrderStatusDTO = new YaoAnKangOrderStatusDTO(order, 11);
                    businessSystemClient.yaoAnKangOrderStatus(yaoAnKangOrderStatusDTO);
                }
            } else if (detail.getState() == WeibaoExpress.STATE_FINISH) {
                order.setDeliveryStatus(ShopOrder.DELIVERY_STATUS_SEND_POST);
                if (Channel.ZHONG_YOU.equals(order.getSource())) {
                    List<OrderGoods> list = orderGoodsService.listByOrderId(order.getId());
                    // 回调接口
                    ZhongYouCallBackDTO zyDTO = new ZhongYouCallBackDTO(order, list, new Date());
                    businessSystemClient.zhongYouCallBack(zyDTO, null);
                } else if (Channel.YAO_AN_KANG.equals(order.getSource())) {
                    YaoAnKangOrderStatusDTO yaoAnKangOrderStatusDTO = new YaoAnKangOrderStatusDTO(order, 20);
                    businessSystemClient.yaoAnKangOrderStatus(yaoAnKangOrderStatusDTO);
                }
            }
            shopOrderMapper.updateById(order);
        }
    }

    @Override
    public CodexWeibao getByBaseId(Long codexId) {
        return this.getOne(
                new LambdaQueryWrapper<CodexWeibao>()
                        .eq(CodexWeibao::getBaseId, codexId)
        );
    }

    @Override
    public void prescriptionPayNotify(PayNotifyDTO dto) {
        HuameiOrder order = huameiOrderService.getByOutTradeNo(dto.getPayOrderNo());
        if (order.getStatus() == ConstantUtil.PRESCRIPTION_ORDER_STATUS_PAID) {
            log.info("已同步成功，退出方法");
            if (dto.getPayOrderId() != null) {
                order.setTransactionNo(dto.getPayOrderId());
                huameiOrderService.updateById(order);
            }
            return;
        }

        order.setStatus(ConstantUtil.PRESCRIPTION_ORDER_STATUS_PAID);
        order.setPayTime(new Date());
        order.setTransactionNo(dto.getPayOrderId());
        huameiOrderService.updateById(order);

        // 修改处方表状态
        Prescription prescription = prescriptionService.getById(order.getPrescriptionId());
        prescription.setOrderStatus(ConstantUtil.PRESCRIPTION_ORDER_STATUS_PAID);
        prescription.setUpdateTime(new Date());

        PersonAddress personAddress = personAddressService.getById(order.getAddressId());

        if (prescription.getMedicalSource() == CodexBase.SOURCE_WEIBAO_AGGREGATE) {
            // 存储快递信息
            HuameiExpress express = new HuameiExpress();
            express.setOrderId(order.getId().toString());
            express.setReceiverMobile(personAddress.getPhone());
            express.setReceiver(personAddress.getRecipient());
            express.setReceiverAddress(personAddress.fullAddress());
            express.setCreateTime(new Date());
            express.setSource(HuameiExpress.SOURCE_PRESCRIPTION);
            huameiExpressService.save(express);
            // 扣减库存
            prescriptionService.reduceCodexStock(order.getPrescriptionId());

            telephoneMaintenanceService.notice("WBJHTCYF");
        }

        log.info("微保订单，准备调用接口确认订单");

        // 默认配置成配货中状态
        prescription.setExpressStatus(ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_WAITING);

        // 异步调用微保确认订单
       WeibaoOrder weibaoOrder = weibaoOrderService.getEnabledByHuameiOrderId(order.getId());
       if (weibaoOrder != null) {
           try {
               weiBaoClient.confirm(weibaoOrder.getOrderNo());
               log.info("微保订单，已确认订单");
           } catch (TimeoutException e) {
               // 订单超时，重新预下单
               log.error("订单超时，重新预下单");
               try {
                   weibaoOrder = reCreateOrder(order, prescription, personAddress, weibaoOrder);
                   weiBaoClient.confirm(weibaoOrder.getOrderNo());
                   log.info("微保订单，已确认订单");
               } catch (Exception ex) {
                   log.error(e.getMessage(), e);
                   ex.printStackTrace();
               }
           } catch (Exception e) {
               log.error(e.getMessage(), e);
               e.printStackTrace();
           }
       }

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

        QuoteInterrogation interrogation = quoteInterrogationService.getById(prescription.getInterrogationId());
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
        } else if (Channel.CHE_ZHU_PU_ZI.equals(interrogation.getSource()) || Channel.CHE_ZHU_PU_ZI_O2O.equals(interrogation.getSource())) {
            businessSystemClient.useReimbursement(order.getDiscountId());
        } else if (pharmacyChannelConfigService.getByChannelBoolean(interrogation.getSource())

        ) {
            businessSystemClient.useReimbursement(order.getDiscountId());
        } else if (Channel.BIZ_SYS_GONG_YIN_AN_SHENG.equals(interrogation.getSource())) {
            // 回调工银
            businessSystemClient.gongYinAnSheng(interrogation.getThirdPartyId(), prescription);
        }
    }

    @Override
    public CodexWeibao getAllInfoById(Long codexId) {
        return this.getBaseMapper().getAllInfoById(codexId);
    }

    private WeibaoOrder reCreateOrder(HuameiOrder order, Prescription prescription, PersonAddress personAddress, WeibaoOrder weibaoOrder) throws Exception {
        // 调用微保接口，生成订单
        WeiBaoCreateOrderDTO dto = new WeiBaoCreateOrderDTO();
        dto.setDeliveryAddress(new DeliveryAddressDTO(personAddress));
        List<WesternPrescriptionItem> items = westernPrescriptionItemService.listByPrescriptionId(prescription.getId());
        for (WesternPrescriptionItem item : items) {
            CodexWeibao weibao = this.getByBaseId(item.getCodexId());
            dto.addMerchant(weibao, item, prescription.getPdfPath());
        }

        WeiBaoCreateOrderRespDTO resp = weiBaoClient.preCreateOrder(dto);
        // 尝试更新价格
        huameiOrderService.updateWeibaoPrice(order, resp);

        weibaoOrder.setIsEnabled(false);
        weibaoOrderService.updateById(weibaoOrder);

        WeibaoOrder newWeibaoOrder = new WeibaoOrder(order.getId(), resp.getOrderNo(), WeibaoOrder.TYPE_SHOP);
        weibaoOrderService.save(weibaoOrder);
        return newWeibaoOrder;
    }
    //@Override
    //public void saveOrUpdateWeibao(List<CodexWeibao> result) {
    //    Pharmacy pharmacy = pharmacyService.getBySource(CodexBase.SOURCE_WEIBAO);
    //    List<PharmacyMenu> menus = pharmacyMenuService.list(
    //            new LambdaQueryWrapper<PharmacyMenu>()
    //                    .eq(PharmacyMenu::getPharmacyId, pharmacy.getId())
    //    );
    //    List<CodexBase> list = result.stream().map(CodexBase::new).collect(Collectors.toList());
    //    codexBaseService.saveOrUpdateBatch(list);
    //    this.saveOrUpdateBatch(result);
    //}
}
