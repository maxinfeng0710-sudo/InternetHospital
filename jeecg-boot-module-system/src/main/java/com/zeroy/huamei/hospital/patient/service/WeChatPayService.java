package com.zeroy.huamei.hospital.patient.service;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.http.ContentType;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.github.binarywang.wxpay.bean.notify.WxPayRefundNotifyResult;
import com.github.binarywang.wxpay.bean.request.WxPayRefundRequest;
import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderRequest;
import com.github.binarywang.wxpay.bean.result.WxPayRefundResult;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.constant.WxPayConstants;
import com.github.binarywang.wxpay.constant.WxPayConstants.TradeType;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.service.impl.WxPayServiceImpl;
import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.common.HttpUtil;
import com.zeroy.huamei.common.TencentApiUtil;
import com.zeroy.huamei.common.wx.SubscribeType;
import com.zeroy.huamei.common.wx.WechatUtils;
import com.zeroy.huamei.hospital.address.entity.PersonAddress;
import com.zeroy.huamei.hospital.address.service.IPersonAddressService;
import com.zeroy.huamei.hospital.afterSaleRecord.entity.AfterSaleRecord;
import com.zeroy.huamei.hospital.afterSaleRecord.service.AfterSaleRecordServiceImpl;
import com.zeroy.huamei.hospital.api.yaoFangWang.resp.HhzkCommonResponse;
import com.zeroy.huamei.hospital.api.yaoFangWang.result.CreateOrderResult;
import com.zeroy.huamei.hospital.api.yaoFangWang.result.GetLogisticTrackResult;
import com.zeroy.huamei.hospital.api.yaoFangWang.result.GetPaymentUrlResult;
import com.zeroy.huamei.hospital.api.yaoFangWang.util.HhzkMockDataGenerator;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.codex.entity.CodexDingDang;
import com.zeroy.huamei.hospital.codex.entity.CodexWeibao;
import com.zeroy.huamei.hospital.codex.mapper.CodexDingDangMapper;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseService;
import com.zeroy.huamei.hospital.codex.service.ICodexWeibaoService;
import com.zeroy.huamei.hospital.doctor.util.PDFUtil;
import com.zeroy.huamei.hospital.express.entity.ExpressConfig;
import com.zeroy.huamei.hospital.express.entity.HuameiExpress;
import com.zeroy.huamei.hospital.express.service.ExpressConfigServiceImpl;
import com.zeroy.huamei.hospital.express.service.HuameiExpressServiceImpl;
import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import com.zeroy.huamei.hospital.familyfiles.service.IFamilyfilesService;
import com.zeroy.huamei.hospital.guanWang.entity.GuanWangPayOrder;
import com.zeroy.huamei.hospital.guanWang.service.GuangWangPayService;
import com.zeroy.huamei.hospital.medicalRecord.entity.MedicalRecord;
import com.zeroy.huamei.hospital.medicalRecord.service.IMedicalRecordService;
import com.zeroy.huamei.hospital.optometryOrder.entity.OptometryOrder;
import com.zeroy.huamei.hospital.optometryOrder.service.OptometryOrderService;
import com.zeroy.huamei.hospital.order.entity.HuameiOrder;
import com.zeroy.huamei.hospital.order.service.HuameiOrderServiceImpl;
import com.zeroy.huamei.hospital.patient.dto.*;
import com.zeroy.huamei.hospital.patient.entity.WechatPayConfig;
import com.zeroy.huamei.hospital.person.entity.Person;
import com.zeroy.huamei.hospital.pharmacy.entity.Pharmacy;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyChannelConfigService;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyService;
import com.zeroy.huamei.hospital.prescription.dto.ItemsDTO;
import com.zeroy.huamei.hospital.prescription.entity.ChinesePrescriptionItem;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import com.zeroy.huamei.hospital.prescription.entity.WesternPrescriptionItem;
import com.zeroy.huamei.hospital.prescription.service.IChinesePrescriptionItemService;
import com.zeroy.huamei.hospital.prescription.service.IPrescriptionService;
import com.zeroy.huamei.hospital.prescription.service.IWesternPrescriptionItemService;
import com.zeroy.huamei.hospital.prescription.vo.WesternPrescriptionItemVO;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationService;
import com.zeroy.huamei.hospital.rpc.business.dto.ZhongYouCallBackDTO;
import com.zeroy.huamei.hospital.rpc.business.dto.cheZhuPuZi.CheZhuPuZiOrderDTO;
import com.zeroy.huamei.hospital.rpc.business.dto.yaoAnKang.YaoAnKangOrderDTO;
import com.zeroy.huamei.hospital.rpc.business.service.IBusinessSystemClient;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.req.PayUrlRequest;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.DdkyBaseResponse;
import com.zeroy.huamei.hospital.rpc.dingdang.service.DdkyShopApiService;
import com.zeroy.huamei.hospital.rpc.dingdang.service.DingDangClient;
import com.zeroy.huamei.hospital.rpc.jingDong.JDClient;
import com.zeroy.huamei.hospital.rpc.jingDong.dto.CheckDTO;
import com.zeroy.huamei.hospital.rpc.jingDong.util.JDConstant;
import com.zeroy.huamei.hospital.rpc.jiuzt.service.IRequestLogService;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.CAClient;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.dto.ResponseDTO;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.dto.SealSignParamDTO;
import com.zeroy.huamei.hospital.rpc.webao.WeiBaoClient;
import com.zeroy.huamei.hospital.rpc.webao.dto.req.WeiBaoCreateOrderDTO;
import com.zeroy.huamei.hospital.rpc.webao.dto.resp.WeiBaoCreateOrderRespDTO;
import com.zeroy.huamei.hospital.rpc.webao.dto.sub.DeliveryAddressDTO;
import com.zeroy.huamei.hospital.rpc.yifeng.YfClient;
import com.zeroy.huamei.hospital.taiKangPayOrder.entity.TaiKangPayConfig;
import com.zeroy.huamei.hospital.taiKangPayOrder.entity.TaiKangPayOrder;
import com.zeroy.huamei.hospital.taiKangPayOrder.service.TaiKangPayService;
import com.zeroy.huamei.hospital.thirdParty.Channel;
import com.zeroy.huamei.hospital.thirdParty.dingdang.entity.DingDangShop;
import com.zeroy.huamei.hospital.thirdParty.dingdang.service.DingDangShopService;
import com.zeroy.huamei.hospital.thirdParty.weibao.entity.WeibaoOrder;
import com.zeroy.huamei.hospital.thirdParty.weibao.entity.WeibaoShop;
import com.zeroy.huamei.hospital.thirdParty.weibao.service.IWeibaoOrderService;
import com.zeroy.huamei.hospital.thirdParty.weibao.service.IWeibaoShopService;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.ZeroyDoctor;
import com.zeroy.huamei.hospital.zeroyDoctor.service.IDoctorService;
import com.zeroy.huamei.hospital.zeroyTelephoneMaintenance.service.ITelephoneMaintenanceService;
import com.zeroy.huamei.shop.entity.InvoiceInformation;
import com.zeroy.huamei.shop.entity.OrderAddress;
import com.zeroy.huamei.shop.entity.OrderGoods;
import com.zeroy.huamei.shop.entity.ShopOrder;
import com.zeroy.huamei.shop.service.IOrderAddressService;
import com.zeroy.huamei.shop.service.IOrderGoodsService;
import com.zeroy.huamei.shop.service.IShopOrderService;
import com.zeroy.huamei.shop.service.InvoiceInformationService;
import io.micrometer.core.instrument.util.StringUtils;
import jodd.util.StringUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.vo.LoginUser;
import org.mvel2.util.Make;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

/**
 * 微信相关处理方法
 * @author Zeroy
 *
 */
@Service
@DS("hmService")
@Slf4j
@ConditionalOnClass(WxPayService.class)
@EnableConfigurationProperties(value = {WechatPayConfig.class, TaiKangPayConfig.class})
@AllArgsConstructor
public class WeChatPayService {

	private WechatPayConfig wechatPayConfig;

	private final IQuoteInterrogationService quoteInterrogationService;
	private final HuameiOrderServiceImpl huameiOrderService;
	private final IShopOrderService shopOrderService;
	private final IOrderAddressService orderAddressService;
	private final IPrescriptionService prescriptionService;
	private final JDClient jdClient;
	private final ExpressConfigServiceImpl expressConfigService;
	private final IPharmacyService pharmacyService;
	private final IPersonAddressService personAddressService;
	private final HuameiExpressServiceImpl huameiExpressService;
	private final IBusinessSystemClient businessSystemClient;
	private final ICodexBaseService codexBaseService;
	private final IWesternPrescriptionItemService westernPrescriptionItemService;
	private final IChinesePrescriptionItemService chinesePrescriptionItemService;
	private final IOrderGoodsService orderGoodsService;
	private final OptometryOrderService optometryOrderService;
	private final WeiBaoClient weiBaoClient;
	private final ICodexWeibaoService codexWeibaoService;
	private final IWeibaoOrderService weibaoOrderService;
	private final ITelephoneMaintenanceService telephoneMaintenanceService;
	private final IWeibaoShopService weibaoShopService;
	private final YfClient yfClient;
	private final InvoiceInformationService invoiceInformationService;
	private final IFamilyfilesService familyfilesService;
	private final IDoctorService zeroyDoctorService;
	private final IMedicalRecordService medicalRecordService;
	private final TaiKangPayService taiKangPayOrderService;
	private final GuangWangPayService guangWangPayService;
	private final IRequestLogService requestLogService;
    private final CAClient caClient;
    private final AfterSaleRecordServiceImpl afterSaleRecordService;
    private final IPharmacyChannelConfigService pharmacyChannelConfigService;
    private final TaiKangPayConfig taiKangPayConfig;
    private final HhzkMockDataGenerator hhzkMockDataGenerator;
    private final DdkyShopApiService ddkyShopApiService;
    private final CodexDingDangMapper codexDingDangMapper;
    private final DingDangClient dingDangClient;
    private final DingDangShopService dingDangShopService;


    public WxPayService wxPayService(Pharmacy pharmacy) {
        WxPayConfig payConfig = new WxPayConfig();
		payConfig.setAppId(wechatPayConfig.getAppIdMiniapp());
		if (pharmacy!=null && pharmacy.getIsMch() != null && pharmacy.getIsMch()) {
			payConfig.setMchId(pharmacy.getMchId());
			payConfig.setMchKey(pharmacy.getMchKey());
            payConfig.setKeyPath(pharmacy.getKeyPath());
            payConfig.setPrivateKeyPath(pharmacy.getPrivateKeyPath());
            payConfig.setPrivateCertPath(pharmacy.getPrivateCertPath());
		} else {
			payConfig.setMchId(wechatPayConfig.getMchId());
			payConfig.setMchKey(wechatPayConfig.getMchKey());
            payConfig.setKeyPath(wechatPayConfig.getKeyPath());
            payConfig.setPrivateKeyPath(wechatPayConfig.getPrivateKeyPath());
            payConfig.setPrivateCertPath(wechatPayConfig.getPrivateCertPath());
		}
        // 可以指定是否使用沙箱环境
        payConfig.setUseSandboxEnv(false);
        payConfig.setSignType("MD5");
        payConfig.setTradeType(TradeType.JSAPI);

        WxPayService wxPayService = new WxPayServiceImpl();
        wxPayService.setConfig(payConfig);
        return wxPayService;
    }

	public WxPayService H5WXPayService(Pharmacy pharmacy) {
		WxPayConfig payConfig = new WxPayConfig();
		payConfig.setAppId(wechatPayConfig.getAppIdMiniapp());
		if (pharmacy!=null && pharmacy.getIsMch() != null && pharmacy.getIsMch()) {
			payConfig.setMchId(pharmacy.getMchId());
			payConfig.setMchKey(pharmacy.getMchKey());
		} else {
			payConfig.setMchId(wechatPayConfig.getMchId());
			payConfig.setMchKey(wechatPayConfig.getMchKey());
		}
		payConfig.setKeyPath(wechatPayConfig.getKeyPath());
		payConfig.setPrivateKeyPath(wechatPayConfig.getPrivateKeyPath());
		payConfig.setPrivateCertPath(wechatPayConfig.getPrivateCertPath());
		// 可以指定是否使用沙箱环境
		payConfig.setUseSandboxEnv(false);
		payConfig.setSignType("MD5");
		payConfig.setTradeType(TradeType.MWEB);

		WxPayService wxPayService = new WxPayServiceImpl();
		wxPayService.setConfig(payConfig);
		return wxPayService;
	}

	public WxPayService newwxPayService(Pharmacy pharmacy) {
		WxPayConfig payConfig = new WxPayConfig();
		payConfig.setAppId("wx272712ca057553fa");
		if (pharmacy!=null && pharmacy.getIsMch() != null && pharmacy.getIsMch()) {
			payConfig.setMchId(pharmacy.getMchId());
			payConfig.setMchKey(wechatPayConfig.getMchKey());
		} else {
			payConfig.setMchId(wechatPayConfig.getMchId());
			payConfig.setMchKey(wechatPayConfig.getMchKey());
		}
		payConfig.setKeyPath(wechatPayConfig.getKeyPath());
		payConfig.setPrivateKeyPath(wechatPayConfig.getPrivateKeyPath());
		payConfig.setPrivateCertPath(wechatPayConfig.getPrivateCertPath());
		// 可以指定是否使用沙箱环境
		payConfig.setUseSandboxEnv(false);
		payConfig.setSignType("MD5");
		payConfig.setTradeType(TradeType.JSAPI);

		WxPayService wxPayService = new WxPayServiceImpl();
		wxPayService.setConfig(payConfig);
		return wxPayService;
	}

	public WxPayService wxPayAppService(Pharmacy pharmacy) {
		WxPayConfig payConfig = new WxPayConfig();
		payConfig.setAppId(wechatPayConfig.getAppIdMiniapp());
		if (pharmacy!=null && pharmacy.getIsMch() != null && pharmacy.getIsMch()) {
			payConfig.setMchId(pharmacy.getMchId());
			payConfig.setMchKey(pharmacy.getMchKey());
            payConfig.setKeyPath(pharmacy.getKeyPath());
            payConfig.setPrivateKeyPath(pharmacy.getPrivateKeyPath());
            payConfig.setPrivateCertPath(pharmacy.getPrivateCertPath());
		} else {
			payConfig.setMchId(wechatPayConfig.getMchId());
			payConfig.setMchKey(wechatPayConfig.getMchKey());
            payConfig.setKeyPath(wechatPayConfig.getKeyPath());
            payConfig.setPrivateKeyPath(wechatPayConfig.getPrivateKeyPath());
            payConfig.setPrivateCertPath(wechatPayConfig.getPrivateCertPath());
		}
		// 可以指定是否使用沙箱环境
		payConfig.setUseSandboxEnv(false);
		payConfig.setSignType("MD5");
		payConfig.setTradeType(TradeType.MWEB);

		WxPayService wxPayService = new WxPayServiceImpl();
		wxPayService.setConfig(payConfig);
		return wxPayService;
	}

    /**
     * 小程序等支付完成后修改订单状态
     * @param wzId
     * @return
     */
	@Transactional
	public synchronized Result<?> interrogationPaySuccess(Long wzId, String transactionId){
		QuoteInterrogation info = quoteInterrogationService.getById(wzId);
		if(null != info && info.getMType() == ConstantUtil.QUOTE_INTERROGATION_M_STATUS_UNPAID) {
			info.setMType(ConstantUtil.QUOTE_INTERROGATION_M_STATUS_PAID);
			info.setInterrogationState(ConstantUtil.QUOTE_INTERROGATION_STATE_WAITING);
			info.setConsultationEndTime(new Date());
			info.setOrderNo(transactionId);
			quoteInterrogationService.updateById(info);
			log.info("微信支付的回调处理:{},处理成功", wzId);
			return Result.OK("操作成功");
		}

		return Result.error("处理失败");
	}

	@Transactional
	public void prescriptionPaySuccess(Long orderId) {
		HuameiOrder order = huameiOrderService.getById(orderId);
		prescriptionPaySuccessCallBack(null, order);
	}

	@Transactional
	public void prescriptionPaySuccess(String outTradeNo, String transactionId) {
		HuameiOrder order = huameiOrderService.getByOutTradeNo(outTradeNo);
		prescriptionPaySuccessCallBack(transactionId, order);
	}

	@Transactional
	public void feeNotify(String outTradeNo, String transactionId) {
		HuameiOrder order = huameiOrderService.getByFeeOutTradeNo(outTradeNo);
		order.setFeeStatus(ConstantUtil.PRESCRIPTION_ORDER_STATUS_PAID);
		order.setFeePayTime(new Date());
		order.setFeeTransactionNo(transactionId);
		huameiOrderService.updateById(order);
		Prescription prescription = prescriptionService.getById(order.getPrescriptionId());
		QuoteInterrogation quoteInterrogation = quoteInterrogationService.getById(prescription.getInterrogationId());
		quoteInterrogation.setFeeStatus(ConstantUtil.PRESCRIPTION_ORDER_STATUS_PAID);
		quoteInterrogationService.updateById(quoteInterrogation);
	}

	private void prescriptionPaySuccessCallBack(String transactionId, HuameiOrder order) {
		if (order.getStatus() == ConstantUtil.PRESCRIPTION_ORDER_STATUS_PAID ||
                order.getStatus() == ConstantUtil.PRESCRIPTION_ORDER_STATUS_REFUND ||
                order.getStatus() == ConstantUtil.PRESCRIPTION_ORDER_STATUS_FIFTEEN) {
			log.info("已同步成功，退出方法");
			if (transactionId != null) {
				order.setTransactionNo(transactionId);
				huameiOrderService.updateById(order);
			}
			return;
		}

		order.setStatus(ConstantUtil.PRESCRIPTION_ORDER_STATUS_PAID);
		order.setPayTime(new Date());
		order.setTransactionNo(transactionId);
		huameiOrderService.updateById(order);

		// 修改处方表状态
		Prescription prescription = prescriptionService.getById(order.getPrescriptionId());
		prescription.setOrderStatus(ConstantUtil.PRESCRIPTION_ORDER_STATUS_PAID);
		prescription.setUpdateTime(new Date());


		PersonAddress personAddress = personAddressService.getById(order.getAddressId());
		if (prescription.getMedicalSource() == CodexBase.SOURCE_QIANBS) {

			// 京东下单并订阅轨迹
			ExpressConfig jdExpressConfig = expressConfigService.getJDConfig();
			Pharmacy pharmacy = pharmacyService.getQianbs();

			List<ItemsDTO> goods = new ArrayList<>();
			if (prescription.getRecipeType() == Prescription.RECIPE_TYPE_CHINESE) {
				List<ChinesePrescriptionItem> items = chinesePrescriptionItemService.listByPrescriptionId(prescription.getId());
				List<CodexBase> codexBaseList = codexBaseService.listByIds(items.stream().map(ChinesePrescriptionItem::getCodexId).collect(Collectors.toList()));
				goods = items.stream().map(ItemsDTO::new).collect(Collectors.toList());
				for (ItemsDTO good : goods) {
					for (CodexBase codexBase : codexBaseList) {
						if (good.getCodexId().equals(codexBase.getId())) {
							good.setBaseInfo(codexBase);
							break;
						}
					}
				}
			} else if (prescription.getRecipeType() == Prescription.RECIPE_TYPE_WESTERN) {
				List<WesternPrescriptionItem> items = westernPrescriptionItemService.listByPrescriptionId(prescription.getId());
				List<CodexBase> codexBaseList = codexBaseService.listByIds(items.stream().map(WesternPrescriptionItem::getCodexId).collect(Collectors.toList()));
				goods = items.stream().map(ItemsDTO::new).collect(Collectors.toList());
				for (ItemsDTO good : goods) {
					for (CodexBase codexBase : codexBaseList) {
						if (good.getCodexId().equals(codexBase.getId())) {
							good.setBaseInfo(codexBase);
							break;
						}
					}
				}
			}
			JSONObject createJDOrderResult = jdClient.createOrder(jdExpressConfig,
					pharmacy,
					personAddress,
					order.getTypeLogistics(),
					goods);

			// 存储快递信息
			HuameiExpress express = new HuameiExpress();
			express.setOrderId(order.getId().toString());
			express.setDelivery("京东");
			express.setDeliveryOrderCode(createJDOrderResult.getJSONObject("data").getString("orderCode"));
			express.setDeliveryWaybillCode(createJDOrderResult.getJSONObject("data").getString("waybillCode"));
			express.setReceiverMobile(personAddress.getPhone());
			express.setReceiver(personAddress.getRecipient());
			express.setReceiverAddress(personAddress.fullAddress());
			express.setCreateTime(new Date());
			express.setSource(HuameiExpress.SOURCE_PRESCRIPTION);
			huameiExpressService.save(express);

			huameiOrderService.sendNotice(order);

			// 扣减库存
			prescriptionService.reduceCodexStock(order.getPrescriptionId());
		} else if (prescription.getMedicalSource() == CodexBase.SOURCE_FUSX
				|| prescription.getMedicalSource() == CodexBase.SOURCE_MUK
				|| prescription.getMedicalSource() == CodexBase.SOURCE_HFQC) {
			// 存储快递信息
			HuameiExpress express = new HuameiExpress();
			express.setOrderId(order.getId().toString());
			express.setReceiverMobile(personAddress.getPhone());
			express.setReceiver(personAddress.getRecipient());
			express.setReceiverAddress(personAddress.fullAddress());
			express.setCreateTime(new Date());
			express.setSource(HuameiExpress.SOURCE_PRESCRIPTION);
			huameiExpressService.save(express);

			// 默认配置成配货中状态
			prescription.setExpressStatus(ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_WAITING);

			huameiOrderService.sendNotice(order);

			// 扣减库存
			prescriptionService.reduceCodexStock(order.getPrescriptionId());
		}else if (prescription.getMedicalSource() == CodexBase.SOURCE_YF) {
			// 存储快递信息
			HuameiExpress express = new HuameiExpress();
			express.setOrderId(order.getId().toString());
			express.setReceiverMobile(personAddress.getPhone());
			express.setReceiver(personAddress.getRecipient());
			express.setReceiverAddress(personAddress.fullAddress());
			express.setCreateTime(new Date());
			express.setSource(HuameiExpress.SOURCE_PRESCRIPTION);
			huameiExpressService.save(express);

			// 默认配置成配货中状态
			prescription.setExpressStatus(ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_WAITING);

			huameiOrderService.sendNotice(order);

			// 扣减库存
			prescriptionService.reduceCodexStock(order.getPrescriptionId());
		} else if (prescription.getMedicalSource() == CodexBase.SOURCE_WEIBAO) {
			log.info("微保订单，准备调用接口确认订单");

			// 默认配置成配货中状态
			prescription.setExpressStatus(ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_WAITING);

			// 异步调用微保确认订单
			WeibaoOrder weibaoOrder = weibaoOrderService.getEnabledByHuameiOrderId(order.getId());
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

		} else if (prescription.getMedicalSource() == CodexBase.SOURCE_WEIBAO_AGGREGATE) {
			// 存储快递信息
			HuameiExpress express = new HuameiExpress();
			express.setOrderId(order.getId().toString());
			express.setReceiverMobile(personAddress.getPhone());
			express.setReceiver(personAddress.getRecipient());
			express.setReceiverAddress(personAddress.fullAddress());
			express.setCreateTime(new Date());
			express.setSource(HuameiExpress.SOURCE_PRESCRIPTION);
			huameiExpressService.save(express);

			// 默认配置成配货中状态
			prescription.setExpressStatus(ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_WAITING);

			// 扣减库存
			prescriptionService.reduceCodexStock(order.getPrescriptionId());

			telephoneMaintenanceService.notice("WBJHTCYF");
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

		// 异步调用业务系统
		new Thread(()->{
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
				ZhongYouCallBackDTO dto = new ZhongYouCallBackDTO(interrogation, order, codexBaseList, null);
				businessSystemClient.zhongYouCallBack(dto, interrogation.getId());
			} else if (Channel.BIZ_SYS_OUTPATIENT_INSURANCE.equals(interrogation.getSource())) {
				businessSystemClient.useReimbursement(order.getDiscountId());
			}  else if (Channel.BIZ_SYS_OUTPATIENT_INSURANCE_SHOP.equals(interrogation.getSource())) {
				businessSystemClient.useReimbursement(order.getDiscountId());
			}   else if (Channel.CHE_ZHU_PU_ZI.equals(interrogation.getSource()) || Channel.CHE_ZHU_PU_ZI_O2O.equals(interrogation.getSource())) {
				CheZhuPuZiOrderDTO dto = new CheZhuPuZiOrderDTO(order, personAddress);
				dto.setThirdPartyId(interrogation.getThirdPartyId());
				List<CodexBase> codexBaseList;
				if (prescription.getRecipeType() == Prescription.RECIPE_TYPE_CHINESE) {
					List<ChinesePrescriptionItem> items = chinesePrescriptionItemService.listByPrescriptionId(prescription.getId());
					codexBaseList = codexBaseService.listByIds(items.stream().map(ChinesePrescriptionItem::getCodexId).collect(Collectors.toList()));
					dto.setChineseItems(items, codexBaseList);
				} else if (prescription.getRecipeType() == Prescription.RECIPE_TYPE_WESTERN) {
					List<WesternPrescriptionItem> items = westernPrescriptionItemService.listByPrescriptionId(prescription.getId());
					codexBaseList = codexBaseService.listByIds(items.stream().map(WesternPrescriptionItem::getCodexId).collect(Collectors.toList()));
					dto.setWesternItems(items, codexBaseList);
					if (codexBaseList.get(0).getSource() == CodexBase.SOURCE_WEIBAO) {
						CodexWeibao codexWeibao = codexWeibaoService.getByBaseId(codexBaseList.get(0).getId());
						WeibaoShop weibaoShop = weibaoShopService.getByShopId(codexWeibao.getMerchantId(), codexWeibao.getShopId());
						dto.setShopType(weibaoShop.getShopType());
					} else {
						dto.setShopType(2);
					}
				}
				businessSystemClient.useReimbursement(order.getDiscountId());
				businessSystemClient.cheZhuPuZiOrder(dto);
			} else if (pharmacyChannelConfigService.getByChannelBoolean(interrogation.getSource())) {
				businessSystemClient.useReimbursement(order.getDiscountId());
			} else if (Channel.BIZ_SYS_GONG_YIN_AN_SHENG.equals(interrogation.getSource())) {
				// 回调工银
				businessSystemClient.gongYinAnSheng(interrogation.getThirdPartyId(), prescription);
			} else if (Channel.YAO_AN_KANG.equals(interrogation.getSource())) {
				YaoAnKangOrderDTO dto = new YaoAnKangOrderDTO(order, interrogation, prescription.getId());
				if (prescription.getRecipeType() == Prescription.RECIPE_TYPE_CHINESE) {
					List<ChinesePrescriptionItem> items = chinesePrescriptionItemService.listByPrescriptionId(prescription.getId());
					List<CodexBase> codexBaseList = codexBaseService.listByIds(items.stream().map(ChinesePrescriptionItem::getCodexId).collect(Collectors.toList()));
					dto.setChineseItems(items, codexBaseList);
				} else if (prescription.getRecipeType() == Prescription.RECIPE_TYPE_WESTERN) {
					List<WesternPrescriptionItem> items = westernPrescriptionItemService.listByPrescriptionId(prescription.getId());
					List<CodexBase> codexBaseList = codexBaseService.listByIds(items.stream().map(WesternPrescriptionItem::getCodexId).collect(Collectors.toList()));
					dto.setWesternItems(items, codexBaseList);
				}
				businessSystemClient.yaoAnKangOrder(dto);
			} else if (Channel.CHE_ZHU_PU_ZI_SAN_QI.equals(interrogation.getSource())) {
				CheZhuPuZiOrderDTO dto = new CheZhuPuZiOrderDTO(order, personAddress);
				dto.setThirdPartyId(interrogation.getThirdPartyId());
				List<CodexBase> codexBaseList;
				if (prescription.getRecipeType() == Prescription.RECIPE_TYPE_CHINESE) {
					List<ChinesePrescriptionItem> items = chinesePrescriptionItemService.listByPrescriptionId(prescription.getId());
					codexBaseList = codexBaseService.listByIds(items.stream().map(ChinesePrescriptionItem::getCodexId).collect(Collectors.toList()));
					dto.setChineseItems(items, codexBaseList);
				} else if (prescription.getRecipeType() == Prescription.RECIPE_TYPE_WESTERN) {
					List<WesternPrescriptionItem> items = westernPrescriptionItemService.listByPrescriptionId(prescription.getId());
					codexBaseList = codexBaseService.listByIds(items.stream().map(WesternPrescriptionItem::getCodexId).collect(Collectors.toList()));
					dto.setWesternItems(items, codexBaseList);
					if (codexBaseList.get(0).getSource() == CodexBase.SOURCE_WEIBAO) {
						CodexWeibao codexWeibao = codexWeibaoService.getByBaseId(codexBaseList.get(0).getId());
						WeibaoShop weibaoShop = weibaoShopService.getByShopId(codexWeibao.getMerchantId(), codexWeibao.getShopId());
						dto.setShopType(weibaoShop.getShopType());
					} else {
						dto.setShopType(2);
					}
				}
				businessSystemClient.cheZhuPuZiOrderThree(dto);
			}
		}).start();
	}

	private WeibaoOrder reCreateOrder(HuameiOrder order, Prescription prescription, PersonAddress personAddress, WeibaoOrder weibaoOrder) throws Exception {
		// 调用微保接口，生成订单
		WeiBaoCreateOrderDTO dto = new WeiBaoCreateOrderDTO();
		dto.setDeliveryAddress(new DeliveryAddressDTO(personAddress));
		List<WesternPrescriptionItem> items = westernPrescriptionItemService.listByPrescriptionId(prescription.getId());
		for (WesternPrescriptionItem item : items) {
			CodexWeibao weibao = codexWeibaoService.getByBaseId(item.getCodexId());
			dto.addMerchant(weibao, item, prescription.getPdfPath());
		}

		WeiBaoCreateOrderRespDTO resp = weiBaoClient.preCreateOrder(dto);
		// 尝试更新价格
		huameiOrderService.updateWeibaoPrice(order, resp);

		weibaoOrder.setIsEnabled(false);
		weibaoOrderService.updateById(weibaoOrder);

		WeibaoOrder newWeibaoOrder = new WeibaoOrder(order.getId(), resp.getOrderNo(), WeibaoOrder.TYPE_PRESCRIPTION);
		weibaoOrderService.save(weibaoOrder);
		return newWeibaoOrder;
	}

	@Transactional
	public void shopPaySuccess(String outTradeNo, String transactionId) {
		ShopOrder order = shopOrderService.getByOutTradeNo(outTradeNo);
		shopPaySuccessCallBack(transactionId, order);
	}

	private void shopPaySuccessCallBack(String transactionId, ShopOrder order) {
		if (order.getStatus() != ShopOrder.STATUS_UNPAID) {
			log.info("已同步成功，退出方法");
			if (transactionId != null) {
				order.setTransactionNo(transactionId);
				shopOrderService.updateById(order);
			}
			return;
		}

		order.setStatus(ShopOrder.STATUS_PAID);
		order.setPayTime(new Date());
		order.setTransactionNo(transactionId);
		shopOrderService.updateById(order);

		if (order.getDeliveryType() == ShopOrder.DELIVERY_TYPE_SELF_PICKUP) {
			return;
		}

		OrderAddress orderAddress = orderAddressService.getByOrderId(order.getId());
		Pharmacy pharmacy = pharmacyService.getBySource(order.getPharmacy());
		if (order.getPharmacy() != CodexBase.SOURCE_WEIBAO && order.getPharmacy() != CodexBase.SOURCE_WEIBAO_AGGREGATE && order.getPharmacy() != CodexBase.SOURCE_SHUWEIKANG && order.getPharmacy() != CodexBase.SOURCE_DINGDANG) {
			// 京东下单并订阅轨迹
			ExpressConfig jdExpressConfig = expressConfigService.getJDConfig();

			List<OrderGoods> orderGoods = orderGoodsService.listByOrderId(order.getId());
			List<CodexBase> codexBaseList = codexBaseService.listByIds(orderGoods.stream().map(OrderGoods::getBizId).collect(Collectors.toList()));
			List<ItemsDTO> goods = orderGoods.stream().map(ItemsDTO::new).collect(Collectors.toList());
			for (ItemsDTO good : goods) {
				for (CodexBase codexBase : codexBaseList) {
					if (good.getCodexId().equals(codexBase.getId())) {
						good.setBaseInfo(codexBase);
						break;
					}
				}
			}

			JSONObject createJDOrderResult = jdClient.createOrder(jdExpressConfig, pharmacy, orderAddress, order.getTypeLogistics(), goods);

			// 存储快递信息
			HuameiExpress express = new HuameiExpress();
			express.setOrderId(order.getId().toString());
			express.setDelivery("京东");
			express.setDeliveryOrderCode(createJDOrderResult.getJSONObject("data").getString("orderCode"));
			express.setDeliveryWaybillCode(createJDOrderResult.getJSONObject("data").getString("waybillCode"));
			express.setReceiverMobile(orderAddress.getPhone());
			express.setReceiver(orderAddress.getName());
			express.setReceiverAddress(orderAddress.getAddress());
			express.setCreateTime(new Date());
			express.setSource(HuameiExpress.SOURCE_SHOP_QIANBS);
			huameiExpressService.save(express);
		}
		huameiOrderService.sendSmsClerk(pharmacy);
		if (order.getPharmacy() == CodexBase.SOURCE_WEIBAO) {
			WeibaoOrder weibaoOrder = weibaoOrderService.getEnabledByHuameiOrderId(order.getId());
			try {
				weiBaoClient.confirm(weibaoOrder.getOrderNo());
				log.info("微保订单，已确认订单");
			} catch (Exception e) {
				log.error(e.getMessage(), e);
				e.printStackTrace();
			}
		}
		new Thread(()->{
			if (Channel.ZHONG_YOU.equals(order.getSource())) {
				List<OrderGoods> list = orderGoodsService.listByOrderId(order.getId());
				ZhongYouCallBackDTO dto = new ZhongYouCallBackDTO(order, list, null);
				businessSystemClient.zhongYouCallBack(dto, null);
			}

			if (Channel.MING_YA.equals(order.getSource()) || Channel.MING_YA_SHOP.equals(order.getSource())) {
				businessSystemClient.mingyaShopOrder(orderAddress.getName(), order.getThirdPartyId(), order.getPayTime());
			}

			if (Channel.YAO_AN_KANG.equals(order.getSource())) {
				List<OrderGoods> list = orderGoodsService.listByOrderId(order.getId());
				YaoAnKangOrderDTO dto = new YaoAnKangOrderDTO(order, list);
				businessSystemClient.yaoAnKangOrder(dto);
			}

			if (Channel.BIZ_SYS_OUTPATIENT_INSURANCE_SHOP.equals(order.getSource())) {
				businessSystemClient.useReimbursement(order.getDiscountId());
			}

			if (Channel.CHE_ZHU_PU_ZI.equals(order.getSource()) || Channel.CHE_ZHU_PU_ZI_O2O.equals(order.getSource())) {
				businessSystemClient.useReimbursement(order.getDiscountId());
				List<OrderGoods> list = orderGoodsService.listByOrderId(order.getId());
				CheZhuPuZiOrderDTO dto = new CheZhuPuZiOrderDTO(order, orderAddress, list);
				businessSystemClient.cheZhuPuZiOrder(dto);
			}
			if (Channel.CHE_ZHU_PU_ZI_SAN_QI.equals(order.getSource())) {
				List<OrderGoods> list = orderGoodsService.listByOrderId(order.getId());
				CheZhuPuZiOrderDTO dto = new CheZhuPuZiOrderDTO(order, orderAddress, list);
				businessSystemClient.cheZhuPuZiOrderThree(dto);
			}
			if (pharmacyChannelConfigService.getByChannelBoolean(order.getSource())
            ) {
				businessSystemClient.useReimbursement(order.getDiscountId());
			}
		}).start();
	}


	public void shopPaySuccessCallBackbuchang(String transactionId, ShopOrder order) {
		order.setStatus(ShopOrder.STATUS_PAID);
		order.setPayTime(new Date());
		order.setTransactionNo(transactionId);
		shopOrderService.updateById(order);
		OrderAddress orderAddress = orderAddressService.getByOrderId(order.getId());
		if (order.getPharmacy() == CodexBase.SOURCE_WEIBAO) {
			WeibaoOrder weibaoOrder = weibaoOrderService.getEnabledByHuameiOrderId(order.getId());
			try {
				weiBaoClient.confirm(weibaoOrder.getOrderNo());
				log.info("微保订单，已确认订单");
			} catch (Exception e) {
				log.error(e.getMessage(), e);
				e.printStackTrace();
			}
		}
		if (Channel.ZHONG_YOU.equals(order.getSource())) {
			List<OrderGoods> list = orderGoodsService.listByOrderId(order.getId());
			ZhongYouCallBackDTO dto = new ZhongYouCallBackDTO(order, list, null);
			businessSystemClient.zhongYouCallBack(dto, null);
		}

		if (Channel.MING_YA.equals(order.getSource()) || Channel.MING_YA_SHOP.equals(order.getSource())) {
			businessSystemClient.mingyaShopOrder(orderAddress.getName(), order.getThirdPartyId(), order.getPayTime());
		}

		if (Channel.YAO_AN_KANG.equals(order.getSource())) {
			List<OrderGoods> list = orderGoodsService.listByOrderId(order.getId());
			YaoAnKangOrderDTO dto = new YaoAnKangOrderDTO(order, list);
			businessSystemClient.yaoAnKangOrder(dto);
		}

		if (Channel.BIZ_SYS_OUTPATIENT_INSURANCE_SHOP.equals(order.getSource())) {
			businessSystemClient.useReimbursement(order.getDiscountId());
		}

		if (Channel.CHE_ZHU_PU_ZI.equals(order.getSource()) || Channel.CHE_ZHU_PU_ZI_O2O.equals(order.getSource())) {
			businessSystemClient.useReimbursement(order.getDiscountId());
			List<OrderGoods> list = orderGoodsService.listByOrderId(order.getId());
			CheZhuPuZiOrderDTO dto = new CheZhuPuZiOrderDTO(order, orderAddress, list);
			businessSystemClient.cheZhuPuZiOrder(dto);
		}
		if (Channel.CHE_ZHU_PU_ZI_SAN_QI.equals(order.getSource())) {
			List<OrderGoods> list = orderGoodsService.listByOrderId(order.getId());
			CheZhuPuZiOrderDTO dto = new CheZhuPuZiOrderDTO(order, orderAddress, list);
			businessSystemClient.cheZhuPuZiOrderThree(dto);
		}
		if (pharmacyChannelConfigService.getByChannelBoolean(order.getSource())) {
			businessSystemClient.useReimbursement(order.getDiscountId());
		}
	}

	/**
	 * 创建问诊微信订单给APP
	 *
	 * @param productTitle 商品标题
	 * @param interrogation   订单
	 * @return
	 */
	public Object createInterrogationOrder(String productTitle,
										   QuoteInterrogation interrogation,
										   String wxid) throws Exception {
		log.info("createOrder:" + productTitle + "/" + interrogation.getInterrogationPrice() + "/" + wxid);
		int money = interrogation.getInterrogationPrice().multiply(new BigDecimal("100")).intValue();

		WxPayUnifiedOrderRequest request = new WxPayUnifiedOrderRequest();
		// 支付描述
		request.setBody(productTitle);
		// 订单号
		request.setOutTradeNo(interrogation.getId().toString());
		// 请按照分填写
		request.setTotalFee(money);
		// 回调链接
		request.setNotifyUrl(wechatPayConfig.getInterrogationNotifyUrl());
		// 终端IP.
		request.setSpbillCreateIp(InetAddress.getLocalHost().getHostAddress());
		// 设置类型为jsapi
		request.setTradeType(WxPayConstants.TradeType.JSAPI);
		//微信openid
		request.setOpenid(wxid);
		// 一定要用 createOrder 不然得自己做二次校验
		return wxPayService(null).createOrder(request);
	}

	/**
	 * 创建处方微信订单给APP
	 *
	 * @param order   订单
	 * @return
	 */
	public Result<?> commissionFee(HuameiOrder order, String wxid) throws Exception {
		log.info("commissionFee:"  + "/" + order.getTotalAmount() + "/" + wxid);
		Prescription prescription = prescriptionService.getById(order.getPrescriptionId());
		int money = new BigDecimal("10").multiply(new BigDecimal("100")).intValue();
		WxPayUnifiedOrderRequest request = new WxPayUnifiedOrderRequest();
		// 支付描述
		request.setBody("患者邮费");
		// 订单号
		String outTradeNo = "DD" + order.getId() + (System.currentTimeMillis() / 1000);
		request.setOutTradeNo(outTradeNo);
		order.setFeeOutTradeNo(outTradeNo);
		order.setFeeStatus(ConstantUtil.PRESCRIPTION_ORDER_STATUS_UNPAID);
		huameiOrderService.updateById(order);
		QuoteInterrogation quoteInterrogation = quoteInterrogationService.getById(prescription.getInterrogationId());
		quoteInterrogation.setFeeStatus(ConstantUtil.PRESCRIPTION_ORDER_STATUS_UNPAID);
		quoteInterrogationService.updateById(quoteInterrogation);
		Pharmacy pharmacy = pharmacyService.getBySource(prescription.getMedicalSource());
		// 请按照分填写
		request.setTotalFee(money);
		request.setNotifyUrl(wechatPayConfig.getCommissionFeeNotifyUrl() + "/" + pharmacy.getSource());
		// 终端IP.
		request.setSpbillCreateIp(InetAddress.getLocalHost().getHostAddress());
		// 设置类型为jsapi
		Object createOrderResult = null;
		request.setTradeType(WxPayConstants.TradeType.JSAPI);
		//微信openid
		request.setOpenid(wxid);
		createOrderResult = wxPayService(null).createOrder(request);
		log.info("统一下单的生成的参数:{}", createOrderResult);
		JSONObject jsonObject = JSONObject.parseObject(JSONObject.toJSONString(createOrderResult));
		jsonObject.put("outTradeNo", order.getId() + order.getAddressId());
		return Result.OK(jsonObject);
	}


	/**
	 * 创建处方微信订单给APP
	 *
	 * @param productTitle 商品标题
	 * @param order   订单
	 * @return
	 */
	public Result<?> createPrescriptionOrder(String productTitle, HuameiOrder order, String wxid, HttpServletRequest req,String paymentIdentifier) throws Exception {
		log.info("createOrder:" + productTitle + "/" + order.getTotalAmount() + "/" + wxid);

		// 如果是微保订单，在这里调用微保接口
		// 如果成功，将接口参数向下传递，创建订单
		// 如果失败，不创建订单
		Prescription prescription = prescriptionService.getById(order.getPrescriptionId());
		QuoteInterrogation interrogation = quoteInterrogationService.getById(prescription.getInterrogationId());
		PersonAddress per = personAddressService.getById(order.getAddressId());
		if(StringUtil.isBlank(per.getDistrictCode())){
			String code = TencentApiUtil.geocoderCode(per.getLng(),per.getLat());
			personAddressService.update(new LambdaUpdateWrapper<PersonAddress>()
					.eq(PersonAddress::getId, per.getId())
					.set(PersonAddress::getDistrictCode,code));
		}
		if (prescription.getMedicalSource() == CodexBase.SOURCE_YF) {
			// 订单号
/*			String outTradeNo = order.getId() + order.getAddressId() + "";
			order.setOutTradeNo(outTradeNo);
			huameiOrderService.updateById(order);*/
			int money = order.getTotalAmount().multiply(new BigDecimal("100")).intValue();
			if (money == 0) {
				return Result.error("该药房不支持0元付款，请选择其它药房");
			}
			/**
			 * 益丰下单接口
			 * 1、成功不做处理
			 * 2、失败进行退款接口调用
			 */
			PersonAddress personAddress = personAddressService.getById(order.getAddressId());
			if(StringUtil.isBlank(personAddress.getDistrictCode())){
				return Result.error("请重新选择地址省市区");
			}
            if (order.getAddressDoctorId() != null) {
                personAddress = personAddressService.getById(order.getAddressDoctorId());
            }
			//商品信息
			List<WesternPrescriptionItemVO> westernPrescriptionItemVOS = westernPrescriptionItemService.getByPrescriptionId(prescription.getId());
			//问诊明细
			//QuoteInterrogation interrogation = quoteInterrogationService.getById(prescription.getInterrogationId());
			//问诊人明细
			Familyfiles familyfiles = familyfilesService.getById(interrogation.getFamilyfilesId());
			//医生信息明细
			ZeroyDoctor zeroyDoctor = zeroyDoctorService.getById(prescription.getOpenDoctorId());
			//门诊病例
			MedicalRecord medicalRecord = medicalRecordService.getOne(new LambdaQueryWrapper<MedicalRecord>()
					.eq(MedicalRecord::getInterrogationId,prescription.getInterrogationId()));
			//发票信息
			InvoiceInformation invoiceInformation = invoiceInformationService.getOne(new LambdaQueryWrapper<InvoiceInformation>()
					.eq(InvoiceInformation::getHuameiOrderId,order.getId()).eq(InvoiceInformation::getType,InvoiceInformation.TYPE_STATUE_2).eq(InvoiceInformation::getStatue,InvoiceInformation.INVOICEINFORMATION_STATUE_1));
            if(StringUtils.isBlank(order.getOutTradeNo())) {
                String resp = yfClient.orderServicSave(prescription,personAddress,westernPrescriptionItemVOS,order,familyfiles,zeroyDoctor,medicalRecord,invoiceInformation);
                JSONObject jsonObject = JSONObject.parseObject(resp);
                Integer code = jsonObject.getInteger("code");
                if(code != 0){
                    return Result.error("支付失败,请稍后重试！");
                } else {
                    // 益丰三方订单号订单号
                    String orderNumber = jsonObject.getString("orderCode");
                    log.info("请求成功: 益丰订单号 = " + orderNumber);
                    // 益丰三方订单号订单号
                    String thirdPartyId = orderNumber;
                    order.setOutTradeNo(thirdPartyId);
                    huameiOrderService.updateById(order);
                    int amount = order.getTotalAmount().multiply(BigDecimal.valueOf(100)).intValue();
					String appRedirectUrl = "/pages-my/my/ownPharmacy/ownPharmacy?id=" + order.getPrescriptionId();
					if ("H5".equals(paymentIdentifier)) {
						appRedirectUrl = wechatPayConfig.getH5hlwyyPayHost()+ "?id=" + prescription.getId();
					}
					return Result.OK(yfClient.createWxPay(wxid,thirdPartyId,amount,appRedirectUrl));                }
            } else {
                int amount = order.getTotalAmount().multiply(BigDecimal.valueOf(100)).intValue();
				String appRedirectUrl = "/pages-my/my/ownPharmacy/ownPharmacy?id=" + order.getPrescriptionId();
				if ("H5".equals(paymentIdentifier)) {
					appRedirectUrl = wechatPayConfig.getH5hlwyyPayHost()+ "?id=" + prescription.getId();
				}
				return Result.OK(yfClient.createWxPay(wxid,order.getOutTradeNo(),amount,appRedirectUrl));            }
		} else if (prescription.getMedicalSource() == CodexBase.SOURCE_YAOFANGWANG) {
            //问诊人明细
            Familyfiles familyfiles = familyfilesService.getById(interrogation.getFamilyfilesId());
            //发票信息
            InvoiceInformation invoiceInformation = invoiceInformationService.getOne(new LambdaQueryWrapper<InvoiceInformation>()
                    .eq(InvoiceInformation::getHuameiOrderId, order.getId()).eq(InvoiceInformation::getType, InvoiceInformation.TYPE_STATUE_2).eq(InvoiceInformation::getStatue, InvoiceInformation.INVOICEINFORMATION_STATUE_1));

            if(StringUtils.isBlank(order.getOutTradeNo())) {
                /**
                 * 商城网下单接口
                 * 1、成功不做处理
                 * 2、失败进行退款接口调用
                 */
                PersonAddress personAddress = personAddressService.getById(order.getAddressId());
                if (StringUtil.isBlank(personAddress.getDistrictCode())) {
                    return Result.error("请重新选择地址省市区");
                }
                //商品信息
                List<WesternPrescriptionItemVO> westernPrescriptionItemVOS = westernPrescriptionItemService.getByPrescriptionId(prescription.getId());
                //医生信息明细
                ZeroyDoctor zeroyDoctor = zeroyDoctorService.getById(prescription.getOpenDoctorId());
                //门诊病例
                MedicalRecord medicalRecord = medicalRecordService.getOne(new LambdaQueryWrapper<MedicalRecord>()
                        .eq(MedicalRecord::getInterrogationId, prescription.getInterrogationId()));

                String clientSource = "miniAppWX";
                String callbackUrl = "/pages-my/my/ownPharmacy/ownPharmacy?id=" + order.getPrescriptionId();
                if ("H5".equals(paymentIdentifier)) {
                    clientSource = "h5";
                    callbackUrl = wechatPayConfig.getH5hlwyyPayHost() + "?id=" + prescription.getId();
                }
                if ("WXH5".equals(paymentIdentifier)) {
                    callbackUrl = wechatPayConfig.getH5hlwyyPayHost() + "?id=" + prescription.getId();
                }
                HhzkCommonResponse<CreateOrderResult> generateCreateOrderDataPrescription = hhzkMockDataGenerator.generateCreateOrderDataPrescription(clientSource,callbackUrl,wxid,prescription, personAddress, westernPrescriptionItemVOS, order, familyfiles, zeroyDoctor, medicalRecord, invoiceInformation);
                if(generateCreateOrderDataPrescription.getCode() != 1){
                    return Result.error("下单请重新操作！");
                }
                CreateOrderResult createOrderResult = generateCreateOrderDataPrescription.getResult();
                order.setOutTradeNo(createOrderResult.getOrderno());
                createOrderResult.setChannelType("YFW");
                huameiOrderService.updateById(order);
                log.info("药房网处方信息下单：{}",generateCreateOrderDataPrescription);
                return Result.OK(createOrderResult);
            } else {
                String clientSource = "miniAppWX";
                if ("H5".equals(paymentIdentifier)) {
                    clientSource = "h5";
                }
                if(invoiceInformation != null) {
                    HhzkCommonResponse<GetLogisticTrackResult> response = hhzkMockDataGenerator.applyInvoice(order.getOutTradeNo(), String.valueOf(familyfiles.getPersonId()), invoiceInformation.getTaxId());
                    if (response.getCode() != 1) {
                        return Result.error(response.getMsg());
                    }
                }
                HhzkCommonResponse<GetPaymentUrlResult> generateGetPaymentUrlData = hhzkMockDataGenerator.generateGetPaymentUrlData(clientSource,wxid,order.getOutTradeNo(), String.valueOf(familyfiles.getPersonId()));
                log.info("商城网订单执行支付逻辑封装参数：{}", generateGetPaymentUrlData);
                if(generateGetPaymentUrlData.getCode() != 1){
                    prescription.setStatus(ConstantUtil.PRESCRIPTION_STATUS_EXPIRED);
                    prescriptionService.updateById(prescription);
                    return Result.error("订单失效重新下单！");
                }
                GetPaymentUrlResult getPaymentUrlResult = generateGetPaymentUrlData.getResult();
                getPaymentUrlResult.setChannelType("YFW");
                return Result.OK(getPaymentUrlResult);
            }
		} else if (prescription.getMedicalSource() == CodexBase.SOURCE_DINGDANG) {
            int money = order.getTotalAmount().multiply(new BigDecimal("100")).intValue();
            if(StringUtils.isEmpty(order.getOutTradeNo())) {
                /**
                 * 叮当下单接口
                 * 1、成功不做处理
                 * 2、失败进行退款接口调用
                 */
                PersonAddress personAddress = personAddressService.getById(order.getAddressId());
                if (StringUtil.isBlank(personAddress.getDistrictCode())) {
                    return Result.error("请重新选择地址省市区");
                }
                //商品信息
                List<WesternPrescriptionItemVO> westernPrescriptionItemVOS = westernPrescriptionItemService.getByPrescriptionId(prescription.getId());
                DingDangShop dingDangShop = dingDangShopService.getByShopId(westernPrescriptionItemVOS.get(0).getMerchantId());
                String shopType = dingDangShop.getShopType();    //1为o2o2为b2c
                if ("1".equals(shopType)) {
                    if (order.getAddressDoctorId() != null) {
                        personAddress = personAddressService.getById(order.getAddressDoctorId());
                    }
                } else {
                    LambdaUpdateWrapper<HuameiOrder> updateWrapper = new LambdaUpdateWrapper<>();
                    updateWrapper.eq(HuameiOrder::getId, order.getId());
                    updateWrapper.set(HuameiOrder::getAddressDoctorId, null);
                    huameiOrderService.update(updateWrapper);
                }
                //问诊人明细
                Familyfiles familyfiles = familyfilesService.getById(interrogation.getFamilyfilesId());
                //发票信息
                InvoiceInformation invoiceInformation = invoiceInformationService.getOne(new LambdaQueryWrapper<InvoiceInformation>()
                        .eq(InvoiceInformation::getHuameiOrderId, order.getId()).eq(InvoiceInformation::getType, InvoiceInformation.TYPE_STATUE_2).eq(InvoiceInformation::getStatue, InvoiceInformation.INVOICEINFORMATION_STATUE_1));
                DdkyBaseResponse<Long> ddkyBaseResponse = dingDangClient.orderServicCfSave(prescription, personAddress, westernPrescriptionItemVOS, order, familyfiles, invoiceInformation);
                if (ddkyBaseResponse.isSuccess()) {
                    log.info("请求成功: 处方叮当订单号 = " + ddkyBaseResponse.getData());
                    order.setOutTradeNo(String.valueOf(ddkyBaseResponse.getData()));
                    huameiOrderService.updateById(order);
                    if (money == 0) {
                        prescriptionPaySuccess(order.getId());
                        return Result.OK();
                    }
                    PayUrlRequest payUrlRequest;
                    if ("H5".equals(paymentIdentifier)) {
                        payUrlRequest = new PayUrlRequest().builder()
                                .thirdOrderId(String.valueOf(order.getId()))
                                .successPayUrl(wechatPayConfig.getH5hlwyyPayHost()+ "?id=" + prescription.getId())
                                .failPayUrl(wechatPayConfig.getH5hlwyyPayHost()+ "?id=" + prescription.getId())
                                .openId(null)
                                .wxPayPath(null)
                                .build();
                    } else {
                        payUrlRequest = new PayUrlRequest().builder()
                                .thirdOrderId(String.valueOf(order.getId()))
                                .successPayUrl("/pages-my/my/ownPharmacy/ownPharmacy?id=" + order.getPrescriptionId())
                                .failPayUrl("/pages-my/my/ownPharmacy/ownPharmacy?id=" + order.getPrescriptionId())
                                .openId(wxid)
                                .wxPayPath("/pages/thirdPay/thirdPay")
                                .build();
                    }
                    DdkyBaseResponse<String> payUrl = ddkyShopApiService.payUrl(payUrlRequest);
                    if (payUrl.isSuccess()) {
                        log.info("请求成功: 叮当支付链接 = " + payUrl.getData());
                        JSONObject jsonObject =new JSONObject();
                        jsonObject.put("url",payUrl.getData());
                        jsonObject.put("channelType","DINGDANG");
                        return Result.OK(jsonObject);
                    } else {
                        log.info("请求失败: 叮当支付链接 = " + payUrl);
                        return Result.error(payUrl.getMsg());
                    }
                }  else {
                    return Result.error("支付失败,请稍后重试！");
                }
            } else {
                if (money == 0) {
                    prescriptionPaySuccess(order.getId());
                    return Result.OK();
                }
                PayUrlRequest payUrlRequest;
                if ("H5".equals(paymentIdentifier)) {
                    payUrlRequest = new PayUrlRequest().builder()
                            .thirdOrderId(String.valueOf(order.getId()))
                            .successPayUrl(wechatPayConfig.getH5hlwyyPayHost() + "?id=" + prescription.getId())
                            .failPayUrl(wechatPayConfig.getH5hlwyyPayHost()+ "?id=" + prescription.getId())
                            .openId(null)
                            .wxPayPath(null)
                            .build();
                } else {
                    payUrlRequest = new PayUrlRequest().builder()
                            .thirdOrderId(String.valueOf(order.getId()))
                            .successPayUrl("/pages-my/my/ownPharmacy/ownPharmacy?id=" + order.getPrescriptionId())
                            .failPayUrl("/pages-my/my/ownPharmacy/ownPharmacy?id=" + order.getPrescriptionId())
                            .openId(wxid)
                            .wxPayPath("/pages/thirdPay/thirdPay")
                            .build();
                }
                DdkyBaseResponse<String> payUrl = ddkyShopApiService.payUrl(payUrlRequest);
                if (payUrl.isSuccess()) {
                    log.info("请求成功: 叮当支付链接 = " + payUrl.getData());
                    JSONObject jsonObject =new JSONObject();
                    jsonObject.put("url",payUrl.getData());
                    jsonObject.put("channelType","DINGDANG");
                    return Result.OK(jsonObject);
                } else {
                    log.info("请求失败: 叮当支付链接 = " + payUrl);
                    return Result.error(payUrl.getMsg());
                }
            }
        }

		int money = order.getTotalAmount().multiply(new BigDecimal("100")).intValue();
		if (money == 0) {
			prescriptionPaySuccess(order.getId());
			return Result.OK();
		}

		WxPayUnifiedOrderRequest request = new WxPayUnifiedOrderRequest();
		// 支付描述
		request.setBody(productTitle);
		// 订单号
		String outTradeNo = order.getId() + order.getAddressId() + "";
		request.setOutTradeNo(outTradeNo);
		order.setOutTradeNo(outTradeNo);
		huameiOrderService.updateById(order);
		Pharmacy pharmacy = pharmacyService.getBySource(prescription.getMedicalSource());
		// 请按照分填写
		request.setTotalFee(money);
		if (pharmacy!=null && pharmacy.getIsMch()!=null && pharmacy.getIsMch()) {
			// 回调链接
			request.setNotifyUrl(wechatPayConfig.getPrescriptionNotifyUrl() + "/" + pharmacy.getSource());
		} else {
			// 回调链接
			request.setNotifyUrl(wechatPayConfig.getPrescriptionNotifyUrl());
		}
		// 终端IP.
		request.setSpbillCreateIp(InetAddress.getLocalHost().getHostAddress());
		// 设置类型为jsapi
		Object createOrderResult = null;
		if ("H5".equals(paymentIdentifier)) {
            if (pharmacy!=null && pharmacy.getIsMch()!=null && pharmacy.getIsMch()) {
                // 回调链接
                request.setNotifyUrl(wechatPayConfig.getPrescriptionNotifyH5Url() + "/" + pharmacy.getSource());
            } else {
                // 回调链接
                request.setNotifyUrl(wechatPayConfig.getPrescriptionNotifyH5Url());
            }
			request.setTradeType(WxPayConstants.TradeType.MWEB);
			request.setAppid(wechatPayConfig.getAppIdMiniapp());
            if (pharmacy!=null && pharmacy.getIsMch() != null && pharmacy.getIsMch()) {
                request.setMchId(pharmacy.getMchId());
            } else {
                request.setMchId(wechatPayConfig.getMchId());
            }
			request.setNonceStr(RandomUtil.randomStringUpper(32));
			JSONObject sceneInfo = new JSONObject();
			sceneInfo.put("h5_info","h5_info");
			sceneInfo.put("type", productTitle);
			sceneInfo.put("wap_url", wechatPayConfig.getH5hlwyyPayHost());
			sceneInfo.put("wap_name", productTitle);
			// H5支付规定ip必须要是客户端ip因此要前端传输
			String ipAddress = req.getHeader("X-Forwarded-For");
			if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
				ipAddress = req.getHeader("Proxy-Client-IP");
			}
			if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
				ipAddress = req.getHeader("WL-Proxy-Client-IP");
			}
			if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
				ipAddress = req.getRemoteAddr();
			}
			String ip = ipAddress.split(",")[0];
			log.info("ip,{}",ip);
			request.setSpbillCreateIp(ip);
			log.info("sceneInfo,{}",sceneInfo);
			request.setSceneInfo(sceneInfo.toJSONString());
			createOrderResult = wxPayAppService(pharmacy).createOrder(request);
			log.info("H5统一下单的生成的参数:{}", createOrderResult);
			JSONObject jsonObject = JSONObject.parseObject(JSONObject.toJSONString(createOrderResult));
			jsonObject.put("outTradeNo", order.getId() + order.getAddressId());
			String mwebUrl = jsonObject.getString("mwebUrl");
			jsonObject.put("mwebUrl", mwebUrl + "&redirect_url=" + wechatPayConfig.getH5hlwyyPayHost() + "?id=" + prescription.getId());
			log.info("H5统一下单的生成的参数jsonObject:{}", jsonObject);
			return Result.OK(jsonObject);
		} else {
			request.setTradeType(WxPayConstants.TradeType.JSAPI);
			//微信openid
			request.setOpenid(wxid);
			// 一定要用 createOrder 不然得自己做二次校验
			createOrderResult = wxPayService(pharmacy).createOrder(request);
		}
		log.info("统一下单的生成的参数:{}", createOrderResult);
		JSONObject jsonObject = JSONObject.parseObject(JSONObject.toJSONString(createOrderResult));
		jsonObject.put("outTradeNo", order.getId() + order.getAddressId());
		return Result.OK(jsonObject);
	}

	/**
	 * 创建商城订单给APP
	 *
	 * @param productTitle 商品标题
	 * @param order   订单
	 * @return
	 */
	public Result<?> createShopOrder(String productTitle, ShopOrder order, String wxid) throws Exception {
		log.info("createOrder:" + productTitle + "/" + order.getTotalAmount() + "/" + wxid);

		// 如果是微保订单，在这里调用微保接口
		// 如果成功，将接口参数向下传递，创建订单
		// 如果失败，不创建订单
		if (order.getPharmacy() == CodexBase.SOURCE_YF) {
			order.setStatus(ShopOrder.STATUS_UNPAID);
			order.setExpireTime(new Date(System.currentTimeMillis() + 1000 * 60 * 30));
			shopOrderService.updateById(order);
			// 订单号
			int money = order.getTotalAmount().multiply(new BigDecimal("100")).intValue();
			if (money == 0) {
				return Result.error("该药房不支持0元付款，请选择其它药房");
			}
			/**
			 * 益丰下单接口
			 * 1、成功不做处理
			 * 2、失败进行退款接口调用
			 */
			OrderAddress orderAddress = orderAddressService.getByOrderId(order.getId());
			if(StringUtil.isBlank(orderAddress.getDistrictCode())){
				return Result.error("请重新选择地址省市区");
			}
			//订单商品
			List<OrderGoods> listOrder = orderGoodsService.listByOrderId(order.getId());
			//发票信息
			InvoiceInformation invoiceInformation = invoiceInformationService.getOne(new LambdaQueryWrapper<InvoiceInformation>()
					.eq(InvoiceInformation::getHuameiOrderId,order.getId()).eq(InvoiceInformation::getType,InvoiceInformation.TYPE_STATUE_1).eq(InvoiceInformation::getStatue,InvoiceInformation.INVOICEINFORMATION_STATUE_1));

            if(StringUtils.isBlank(order.getOutTradeNo())) {
                String resp = yfClient.orderServicSaveFcf(orderAddress,listOrder,order,invoiceInformation);
                JSONObject jsonObject = JSONObject.parseObject(resp);
                Integer code = jsonObject.getInteger("code");
                if(code != 0 ){
                    return Result.error("支付失败,请稍后重试！");
                } else {
                    // 益丰三方订单号订单号
                    String orderNumber = jsonObject.getString("orderCode");
                    log.info("请求成功: 益丰订单号 = " + orderNumber);
                    String thirdPartyId = orderNumber;
                    order.setOutTradeNo(thirdPartyId);
                    shopOrderService.updateById(order);
                    int amount = order.getTotalAmount().multiply(BigDecimal.valueOf(100)).intValue();
                    return Result.OK(yfClient.createWxPay(wxid,thirdPartyId,amount,"/pages-my/my/orderCarList/orderCarList?id=" + order.getId()));
                }
            } else {
                int amount = order.getTotalAmount().multiply(BigDecimal.valueOf(100)).intValue();
                return Result.OK(yfClient.createWxPay(wxid,order.getOutTradeNo(),amount,"/pages-my/my/orderCarList/orderCarList?id=" + order.getId()));
            }
		} else if (order.getPharmacy() == CodexBase.SOURCE_YAOFANGWANG) {
            //无三方订单号执行创建订单
            //发票信息
            InvoiceInformation invoiceInformation = invoiceInformationService.getOne(new LambdaQueryWrapper<InvoiceInformation>()
                    .eq(InvoiceInformation::getHuameiOrderId, order.getId()).eq(InvoiceInformation::getType, InvoiceInformation.TYPE_STATUE_1).eq(InvoiceInformation::getStatue, InvoiceInformation.INVOICEINFORMATION_STATUE_1));
            if(StringUtils.isBlank(order.getOutTradeNo())) {
                // 订单号
                order.setStatus(ShopOrder.STATUS_UNPAID);
                order.setExpireTime(new Date(System.currentTimeMillis() + 1000 * 60 * 30));
                /**
                 * 药房网下单接口
                 * 1、成功不做处理
                 * 2、失败进行退款接口调用
                 */
                OrderAddress orderAddress = orderAddressService.getByOrderId(order.getId());
                if (StringUtil.isBlank(orderAddress.getDistrictCode())) {
                    return Result.error("请重新选择地址省市区");
                }
                //订单商品
                List<OrderGoods> listOrder = orderGoodsService.listByOrderId(order.getId());
                HhzkCommonResponse<CreateOrderResult> generateCreateOrderDataShopJSON = hhzkMockDataGenerator.generateCreateOrderDataShop(wxid,orderAddress, listOrder, order, invoiceInformation);
                log.info("商城网订单封装参数：{}", generateCreateOrderDataShopJSON);
                if(generateCreateOrderDataShopJSON.getCode() != 1){
                    return Result.error("下单失败请重新操作！");
                }
                //返回订单ID
                CreateOrderResult createOrderResult = generateCreateOrderDataShopJSON.getResult();
                order.setOutTradeNo(createOrderResult.getOrderno());
                shopOrderService.updateById(order);
                createOrderResult.setChannelType("YFW");
                return Result.OK(createOrderResult);
            } else {
                //有三方订单号执行支付逻辑
                if(invoiceInformation != null) {
                    HhzkCommonResponse<GetLogisticTrackResult> response = hhzkMockDataGenerator.applyInvoice(order.getOutTradeNo(), String.valueOf(order.getPersonId()), invoiceInformation.getTaxId());
                    if (response.getCode() != 1) {
                        return Result.error(response.getMsg());
                    }
                }
                HhzkCommonResponse<GetPaymentUrlResult> generateGetPaymentUrlData = hhzkMockDataGenerator.generateGetPaymentUrlData("miniAppWX",wxid,order.getOutTradeNo(), String.valueOf(order.getPersonId()));
                log.info("商城网订单执行支付逻辑封装参数：{}", generateGetPaymentUrlData);
                if(generateGetPaymentUrlData.getCode() != 1){
                    order.setStatus(ShopOrder.STATUS_EXPIRE);
                    shopOrderService.updateById(order);
                    return Result.error("订单失效！");
                }
                GetPaymentUrlResult getPaymentUrlResult = generateGetPaymentUrlData.getResult();
                getPaymentUrlResult.setChannelType("YFW");
                return Result.OK(getPaymentUrlResult);
            }
		} else if (order.getPharmacy() == CodexBase.SOURCE_DINGDANG) {
            // 订单号
            order.setStatus(ShopOrder.STATUS_UNPAID);
            order.setExpireTime(new Date(System.currentTimeMillis() + 1000 * 60 * 30));
            shopOrderService.updateById(order);
            /**
             * 叮当下单接口
             * 1、成功不做处理
             * 2、失败进行退款接口调用
             */
            OrderAddress orderAddress = orderAddressService.getByOrderId(order.getId());
            if(StringUtil.isBlank(orderAddress.getDistrictCode())){
                return Result.error("请重新选择地址省市区");
            }
            //订单商品
            List<OrderGoods> listOrder = orderGoodsService.listByOrderId(order.getId());
            //发票信息
            InvoiceInformation invoiceInformation = invoiceInformationService.getOne(new LambdaQueryWrapper<InvoiceInformation>()
                    .eq(InvoiceInformation::getHuameiOrderId,order.getId()).eq(InvoiceInformation::getType,InvoiceInformation.TYPE_STATUE_1).eq(InvoiceInformation::getStatue,InvoiceInformation.INVOICEINFORMATION_STATUE_1));

            OrderGoods tmp = listOrder.get(0);
            CodexDingDang codexDingDang = codexDingDangMapper.selectOne(
                    new LambdaQueryWrapper<CodexDingDang>()
                            .eq(CodexDingDang::getBaseId, tmp.getBizId())
            );
            if(StringUtils.isEmpty(order.getOutTradeNo())) {
                DdkyBaseResponse<Long> ddkyBaseResponse = dingDangClient.orderServicSave(orderAddress, listOrder, order, invoiceInformation, codexDingDang);
                if (ddkyBaseResponse.isSuccess()) {
                    log.info("请求成功: 叮当订单号 = " + ddkyBaseResponse.getData());
                    order.setOutTradeNo(String.valueOf(ddkyBaseResponse.getData()));
                    shopOrderService.updateById(order);
                    int money = order.getTotalAmount().multiply(new BigDecimal("100")).intValue();
                    if (money == 0) {
                        shopPaySuccessCallBack(null, order);
                        return Result.OK();
                    }
                    PayUrlRequest payUrlRequest = new PayUrlRequest().builder()
                            .thirdOrderId(String.valueOf(order.getId()))
                            .successPayUrl("/pages-my/my/orderCarList/orderCarList?id=" + order.getId())
                            .failPayUrl("/pages-my/my/orderCarList/orderCarList?id=" + order.getId())
                            .openId(wxid)
                            .wxPayPath("/pages/thirdPay/thirdPay")
                            .build();
                    ;
                    DdkyBaseResponse<String> payUrl = ddkyShopApiService.payUrl(payUrlRequest);
                    if (payUrl.isSuccess()) {
                        log.info("请求成功: 叮当支付链接 = " + payUrl.getData());
                        JSONObject jsonObject =new JSONObject();
                        jsonObject.put("url",payUrl.getData());
                        jsonObject.put("channelType","DINGDANG");
                        return Result.OK(jsonObject);
                    } else {
                        log.info("请求失败: 叮当支付链接 = " + payUrl);
                        return Result.error(payUrl.getMsg());
                    }
                } else {
                    return Result.error("支付失败,请稍后重试！");
                }
            } else {
                int money = order.getTotalAmount().multiply(new BigDecimal("100")).intValue();
                if (money != 0) {
                    PayUrlRequest payUrlRequest = new PayUrlRequest().builder()
                            .thirdOrderId(String.valueOf(order.getId()))
                            .successPayUrl("/pages-my/my/orderCarList/orderCarList?id=" + order.getId())
                            .failPayUrl("/pages-my/my/orderCarList/orderCarList?id=" + order.getId())
                            .openId(wxid)
                            .wxPayPath("/pages/thirdPay/thirdPay")
                            .build();
                    ;
                    DdkyBaseResponse<String> payUrl = ddkyShopApiService.payUrl(payUrlRequest);
                    if (payUrl.isSuccess()) {
                        log.info("请求成功: 叮当支付链接 = " + payUrl.getData());
                        JSONObject jsonObject =new JSONObject();
                        jsonObject.put("url",payUrl.getData());
                        jsonObject.put("channelType","DINGDANG");
                        return Result.OK(jsonObject);
                    } else {
                        log.info("请求失败: 叮当支付链接 = " + payUrl);
                        return Result.error(payUrl.getMsg());
                    }
                } else {
                    shopPaySuccessCallBack(null, order);
                }
            }
            return Result.OK();
        }

		WxPayUnifiedOrderRequest request = new WxPayUnifiedOrderRequest();
		// 支付描述
		request.setBody(productTitle);
		// 订单号
		String outTradeNo = order.getId() + System.currentTimeMillis() + "";
		request.setOutTradeNo(outTradeNo);

		// 扣减库存
		shopOrderService.reduceStock(order);
		// 修改订单状态
		order.setOutTradeNo(outTradeNo);
		order.setStatus(ShopOrder.STATUS_UNPAID);
		order.setCreateTime(new Date());
		order.setExpireTime(new Date(System.currentTimeMillis() + 1000 * 60 * 30));
		shopOrderService.updateById(order);

		int money = order.getTotalAmount().multiply(new BigDecimal("100")).intValue();
		if (money == 0) {
			shopPaySuccessCallBack(null, order);
			return Result.OK();
		}

		Pharmacy pharmacy = pharmacyService.getQianbs();
		// 请按照分填写
		request.setTotalFee(money);
		if (pharmacy!=null && pharmacy.getIsMch()!=null && pharmacy.getIsMch()) {
			// 回调链接
			request.setNotifyUrl(wechatPayConfig.getQianbsShopNotifyUrl() + "/" + pharmacy.getSource());
		} else if (order.getPharmacy() == CodexBase.SOURCE_SHUWEIKANG) {
            request.setNotifyUrl(wechatPayConfig.getShuwkShopNotifyUrl());
        }else {
			// 回调链接
			request.setNotifyUrl(wechatPayConfig.getQianbsShopNotifyUrl());
		}
		// 终端IP.
		request.setSpbillCreateIp(InetAddress.getLocalHost().getHostAddress());
		// 设置类型为jsapi
		request.setTradeType(WxPayConstants.TradeType.JSAPI);
		//微信openid
		request.setOpenid(wxid);
		// 一定要用 createOrder 不然得自己做二次校验
		return Result.OK(wxPayService(pharmacy).createOrder(request));
	}



	public Object createOptometryOrder(OptometryDTO dto,OptometryOrder order) {
		String title = dto.getTitle();
		BigDecimal amount = BigDecimal.valueOf(299);
		try {
			int money = amount.multiply(new BigDecimal("100")).intValue();
			WxPayUnifiedOrderRequest request = new WxPayUnifiedOrderRequest();
			// 支付描述
			request.setBody(title);
			// 订单号
			request.setOutTradeNo(order.getId()+"");
			// 回调链接
			request.setNotifyUrl(wechatPayConfig.getOptometryNotifyUrl());
			// 终端IP.
			request.setSpbillCreateIp(InetAddress.getLocalHost().getHostAddress());
			// 设置类型为jsapi
			request.setTradeType(WxPayConstants.TradeType.JSAPI);
			// 请按照分填写
			request.setTotalFee(money);
			//微信openid
			request.setOpenid(dto.getOpenId());
			// 一定要用 createOrder 不然得自己做二次校验
			log.info("createOrder:" + title + "/" + order + "/" + dto.getOpenId());
			return wxPayService(null).createOrder(request);
		} catch (Exception e) {
			e.printStackTrace();
			log.error("pay error: " + order.getId() + "/" + e.getMessage());
		}
		return null;
	}


	public Object createTaiKangOrder(TaiKangDTO dto, TaiKangPayOrder order, HttpServletRequest httpServletRequest,String taiKangPayHost) {
		BigDecimal amount = BigDecimal.valueOf(dto.getPayAmount());
		String ipAddress = httpServletRequest.getHeader("X-Forwarded-For");

		if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
			ipAddress = httpServletRequest.getHeader("Proxy-Client-IP");
		}
		if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
			ipAddress = httpServletRequest.getHeader("WL-Proxy-Client-IP");
		}
		if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
			ipAddress = httpServletRequest.getRemoteAddr();
		}

		try {
			String ip = ipAddress.split(",")[0];
			log.info("ip,{}",ip);
			WxPayUnifiedOrderRequest request = new WxPayUnifiedOrderRequest();
//			appid
			request.setAppid(wechatPayConfig.getAppIdMiniapp());
//			mchid
			request.setMchId(wechatPayConfig.getMchId());
//			随机数
			request.setNonceStr(RandomUtil.randomStringUpper(32));
			// 支付描述
			request.setBody("挂号垫付金额");
			// 订单号
			request.setOutTradeNo(order.getId()+"");
			// 回调链接
			request.setNotifyUrl(wechatPayConfig.getTaiKangNotifyUrl());
			// H5支付规定ip必须要是客户端ip因此要前端传输
			request.setSpbillCreateIp(ip);
			// 设置类型为jsapi
			request.setTradeType(TradeType.MWEB);
			// 请按照分填写
			request.setTotalFee(amount.intValue());

			JSONObject sceneInfo = new JSONObject();
			sceneInfo.put("h5_info","h5_info");
			sceneInfo.put("type","挂号垫付金额");
			sceneInfo.put("wap_url",taiKangPayHost+"tkgh?orderId="+dto.getOrderId());
			sceneInfo.put("wap_name","挂号垫付金额支付");

			log.info("sceneInfo,{}",sceneInfo);

			request.setSceneInfo(sceneInfo.toJSONString());


			// 一定要用 createOrder 不然得自己做二次校验
//			log.info("createOrder:" + title + "/" + order + "/" + dto.getOpenId());
			return wxPayService(null).createOrder(request);
		} catch (Exception e) {
			e.printStackTrace();
			log.error("pay error: " + order.getId() + "/" + e.getMessage());
		}
		return null;
	}





	public Object createMallOrder(MallDTO dto,HttpServletRequest httpServletRequest, String mallHost) {
		BigDecimal amount = new BigDecimal(dto.getPayAmount()).multiply(new BigDecimal("100"));
		String ipAddress = httpServletRequest.getHeader("X-Forwarded-For");

		if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
			ipAddress = httpServletRequest.getHeader("Proxy-Client-IP");
		}
		if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
			ipAddress = httpServletRequest.getHeader("WL-Proxy-Client-IP");
		}
		if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
			ipAddress = httpServletRequest.getRemoteAddr();
		}

		try {
			String ip = ipAddress.split(",")[0];
			log.info("ip,{}",ip);
			WxPayUnifiedOrderRequest request = new WxPayUnifiedOrderRequest();
//			appid
			request.setAppid(wechatPayConfig.getAppIdMiniapp());
//			mchid
			request.setMchId(wechatPayConfig.getMchId());
//			随机数
			request.setNonceStr(RandomUtil.randomStringUpper(32));
			// 支付描述
			request.setBody(dto.getProductDescription());
			// 订单号
			request.setOutTradeNo(dto.getOrderId());
			// 回调链接
			request.setNotifyUrl(dto.getCallbackUrl());
			// H5支付规定ip必须要是客户端ip因此要前端传输
			request.setSpbillCreateIp(ip);
			// 设置类型为jsapi
			request.setTradeType(TradeType.MWEB);
			// 请按照分填写
			request.setTotalFee(amount.intValue());

			JSONObject sceneInfo = new JSONObject();
			sceneInfo.put("h5_info","h5_info");
			sceneInfo.put("type",dto.getProductDescription());
			sceneInfo.put("wap_url","https://app.hmhlwyy.com/payres");
			sceneInfo.put("wap_name",dto.getProductDescription());

			log.info("sceneInfo,{}",sceneInfo);

			request.setSceneInfo(sceneInfo.toJSONString());


			// 一定要用 createOrder 不然得自己做二次校验
//			log.info("createOrder:" + title + "/" + order + "/" + dto.getOpenId());
			return H5WXPayService(null).createOrder(request);
		} catch (Exception e) {
			e.printStackTrace();
			log.error("pay error: " + dto.getOrderId() + "/" + e.getMessage());
		}
		return null;
	}

	public Object externalAppPay(ExternalAppPayDTO dto, HttpServletRequest httpServletRequest, String externalCallBack, String externalJumpUrl) {
		log.info("dto:{}",dto);
		BigDecimal amount = BigDecimal.valueOf(dto.getPayAmount() * 100);
		String ipAddress = httpServletRequest.getHeader("X-Forwarded-For");

		if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
			ipAddress = httpServletRequest.getHeader("Proxy-Client-IP");
		}
		if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
			ipAddress = httpServletRequest.getHeader("WL-Proxy-Client-IP");
		}
		if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
			ipAddress = httpServletRequest.getRemoteAddr();
		}

		try {
			String ip = ipAddress.split(",")[0];
			log.info("ip,{}",ip);
			WxPayUnifiedOrderRequest request = new WxPayUnifiedOrderRequest();
//			appid
			request.setAppid(wechatPayConfig.getAppIdMiniapp());
//			mchid
			request.setMchId(wechatPayConfig.getMchId());
//			随机数
			request.setNonceStr(RandomUtil.randomStringUpper(32));
			// 支付描述
			request.setBody(dto.getProductDescription());
			// 订单号
			request.setOutTradeNo(dto.getOrderId());
			// 回调链接
			request.setNotifyUrl(externalCallBack);
			// H5支付规定ip必须要是客户端ip因此要前端传输
			request.setSpbillCreateIp(ip);
			// 设置类型为jsapi
			request.setTradeType(TradeType.JSAPI);
			// 请按照分填写
			request.setTotalFee(amount.intValue());
			// openid JSAPI必填
			request.setOpenid(dto.getOpenId());
			JSONObject sceneInfo = new JSONObject();
			sceneInfo.put("h5_info","h5_info");
			sceneInfo.put("type",dto.getProductDescription());
			sceneInfo.put("wap_url",externalJumpUrl);
			sceneInfo.put("wap_name",dto.getProductDescription());

			log.info("sceneInfo,{}",sceneInfo);

//			request.setSceneInfo(sceneInfo.toJSONString());


			// 一定要用 createOrder 不然得自己做二次校验
//			log.info("createOrder:" + title + "/" + order + "/" + dto.getOpenId());
			return newwxPayService(null).createOrder(request);
		} catch (Exception e) {
			e.printStackTrace();
			log.error("pay error: " + dto.getOrderId() + "/" + e.getMessage());
		}
		return null;
	}

    public Object fescoExternalAppPay(ExternalAppPayDTO dto, HttpServletRequest httpServletRequest, String externalCallBack, String externalJumpUrl) {
        log.info("fesco商城支付dto:{}",dto);
        BigDecimal amount = BigDecimal.valueOf(dto.getPayAmount() * 100);
        String ipAddress = httpServletRequest.getHeader("X-Forwarded-For");

        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = httpServletRequest.getHeader("Proxy-Client-IP");
        }
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = httpServletRequest.getHeader("WL-Proxy-Client-IP");
        }
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = httpServletRequest.getRemoteAddr();
        }

        try {
            String ip = ipAddress.split(",")[0];
            log.info("ip,{}",ip);
            WxPayUnifiedOrderRequest request = new WxPayUnifiedOrderRequest();
//			appid
            request.setAppid(wechatPayConfig.getAppIdMiniapp());
//			mchid
            request.setMchId(wechatPayConfig.getMchId());
//			随机数
            request.setNonceStr(RandomUtil.randomStringUpper(32));
            // 支付描述
            request.setBody(dto.getProductDescription());
            // 订单号
            request.setOutTradeNo(dto.getOrderId());
            // 回调链接
            request.setNotifyUrl(externalCallBack);
            // H5支付规定ip必须要是客户端ip因此要前端传输
            request.setSpbillCreateIp(ip);
            // 设置类型为jsapi
            request.setTradeType(TradeType.JSAPI);
            // 请按照分填写
            request.setTotalFee(amount.intValue());
            // openid JSAPI必填
            request.setOpenid(dto.getOpenId());
//            product_id
//            request.setProductId(dto.getOrderId());
//            JSONObject sceneInfo = new JSONObject();
//            sceneInfo.put("h5_info","h5_info");
//            sceneInfo.put("type",dto.getProductDescription());
//            sceneInfo.put("wap_url",externalJumpUrl);
//            sceneInfo.put("wap_name",dto.getProductDescription());

//            log.info("sceneInfo,{}",sceneInfo);

//			request.setSceneInfo(sceneInfo.toJSONString());


            // 一定要用 createOrder 不然得自己做二次校验
//			log.info("createOrder:" + title + "/" + order + "/" + dto.getOpenId());
            return newwxPayService(null).createOrder(request);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("pay error: " + dto.getOrderId() + "/" + e.getMessage());
        }
        return null;
    }


	public Object createGuanWangOrder(GuanWangDTO dto, GuanWangPayOrder order, HttpServletRequest httpServletRequest) {
		BigDecimal amount = BigDecimal.valueOf(dto.getPayAmount());
		String ipAddress = httpServletRequest.getHeader("X-Forwarded-For");
		if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
			ipAddress = httpServletRequest.getHeader("Proxy-Client-IP");
		}
		if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
			ipAddress = httpServletRequest.getHeader("WL-Proxy-Client-IP");
		}
		if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
			ipAddress = httpServletRequest.getRemoteAddr();
		}
		try {
			String ip = ipAddress.split(",")[0];
			log.info("ip,{}",ip);
			WxPayUnifiedOrderRequest request = new WxPayUnifiedOrderRequest();
//			appid
			request.setAppid("wx272712ca057553fa");
//			mchid
			request.setMchId(wechatPayConfig.getMchId());
//			随机数
			request.setNonceStr(RandomUtil.randomStringUpper(32));
			// 支付描述
			request.setBody("互联网医院支付金额");
			// 订单号
			request.setOutTradeNo(order.getId()+"");
			// 回调链接
			request.setNotifyUrl(wechatPayConfig.getGuanWangNotifyUrl());
			// H5支付规定ip必须要是客户端ip因此要前端传输
			request.setSpbillCreateIp(ip);
			// 设置类型为jsapi
			request.setTradeType(TradeType.NATIVE);
			request.setProductId(String.valueOf(order.getId()));
			// 请按照分填写
			request.setTotalFee(amount.intValue());
			return wxPayService(null).createOrder(request);
		} catch (Exception e) {
			e.printStackTrace();
			log.error("pay error: " + order.getId() + "/" + e.getMessage());
		}
		return null;
	}

    /**
     * 退款
     */
    public Result<?> refund(QuoteInterrogation interrogation, Person person) {
        WxPayRefundRequest wxPayRefundRequest = new WxPayRefundRequest();
        wxPayRefundRequest.setTransactionId(interrogation.getOrderNo());
        wxPayRefundRequest.setOutRefundNo(String.valueOf(System.currentTimeMillis()));
		int totalFee = interrogation.getInterrogationPrice().multiply(new BigDecimal("100")).intValue();
        wxPayRefundRequest.setTotalFee(totalFee);
        wxPayRefundRequest.setRefundFee(totalFee);
        wxPayRefundRequest.setNotifyUrl(wechatPayConfig.getRefundNotifyUrl() + "/interrogation");
        try {
            WxPayRefundResult refund = wxPayService(null).refundV2(wxPayRefundRequest);
			log.info("WxPayRefundResult:{}", JSON.toJSONString(refund));
            if ("SUCCESS".equals(refund.getReturnCode())) {
				WechatUtils.sendSubscribe(SubscribeType.REFUND, person.getWechatId(), "/pages/index/index");
                return Result.OK();
            } else {
				return Result.error(refund.getReturnMsg());
			}
        } catch (WxPayException e) {
            e.printStackTrace();
        	log.error("refund error: "+interrogation+"/"+e.getMessage());
			return Result.error(e.getMessage());
		}
    }

    @Transactional(rollbackFor = Exception.class)
	public void optometryPaySuccessCall(long parseLong, String transactionId) {
		OptometryOrder order = optometryOrderService.getById(parseLong);
		if (order != null && order.getStatus() == ConstantUtil.OPTOMETRY_STATUS_UNPAID){
			order.setStatus(ConstantUtil.OPTOMETRY_STATUS_PAID);
			order.setOutTradeNo(transactionId);
			optometryOrderService.updateById(order);
			CompletableFuture.supplyAsync(() -> {
				try {
					Thread.sleep(1000);
					log.info("异步请求卡号卡密");
					businessSystemClient.internetHospitalImportUser(order);
				}catch (Exception e){
					log.error(e.getLocalizedMessage());
				}
				return null;
			});
		}

	}


	@Transactional(rollbackFor = Exception.class)
	public void taiKangPaySuccessCall(long parseLong, String transactionId) {
    	log.info("parseLong,{}",parseLong);
		TaiKangPayOrder payOrder = taiKangPayOrderService.getById(parseLong);
		if (payOrder != null && payOrder.getStatus() == ConstantUtil.TAIKANG_STATUS_UNPAID){
			payOrder.setStatus(ConstantUtil.OPTOMETRY_STATUS_PAID);
			payOrder.setOutTradeNo(transactionId);
			payOrder.setUpdateTime(new Date());
			taiKangPayOrderService.updateById(payOrder);
			CompletableFuture.supplyAsync(() -> {
				try {
					Thread.sleep(1000);
					log.info("异步回调");
					businessSystemClient.taiKangCallBackState(payOrder);
				}catch (Exception e){
					log.error(e.getLocalizedMessage());
				}
				return null;
			});
		}

	}

	@Transactional(rollbackFor = Exception.class)
	public void externalAppPaySuccessCall(long parseLong, String host) {
		log.info("parseLong,{}",parseLong);
		CompletableFuture.supplyAsync(() -> {
			try {
				Thread.sleep(1000);
				log.info("统一微信支付异步回调");
				JSONObject param = new JSONObject();
				param.put("orderId",parseLong);
				param.put("notifyType",1);
				param.put("orderStatus",2);
				HttpResponse response = HttpRequest.post(host)
						.header("Content-Type", ContentType.JSON.toString())
						.body(param.toString())
						.execute();
				log.info("response:{}",response);
			}catch (Exception e){
				log.error(e.getLocalizedMessage());
			}
			return null;
		});
	}

	public static void main(String[] args) {
		JSONObject param = new JSONObject();
		param.put("orderId","341231321");
		param.put("notifyType",1);
		param.put("orderStatus",2);
		JSONObject responseJSON = HttpUtil.postForm("https://ztportalapi.hmhlwyy.com:8001/common/order/wxPay/paySus", param);
		System.out.println(responseJSON);
	}

	@Transactional(rollbackFor = Exception.class)
	public void guanWangPaySuccessCall(long parseLong, String transactionId) {
		log.info("parseLong,{}",parseLong);
		GuanWangPayOrder payOrder = guangWangPayService.getById(parseLong);
		if (payOrder != null && payOrder.getStatus() == ConstantUtil.TAIKANG_STATUS_UNPAID){
			payOrder.setStatus(ConstantUtil.OPTOMETRY_STATUS_PAID);
			payOrder.setOutTradeNo(transactionId);
			payOrder.setUpdateTime(new Date());
			guangWangPayService.updateById(payOrder);
		}

	}

	/**
	 * 用户退款
	 */
	public Result<?> onlineRefund(RefundDTO refundDTO, String type) {
		LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		String realName = null;
		if(sysUser != null){
			realName = sysUser.getRealname();
		} else {
			realName = "admin";
		}
		AfterSaleRecord afterSaleRecord = new AfterSaleRecord();
		log.info("操作人:{}",realName);
		String id = null;
		String transactionId = null;
		BigDecimal totalAmount = null;
		BigDecimal totalDiscount = null;
		HuameiOrder huameiOrder =null;
		Prescription prescriptionOne =null;
		ShopOrder shopOrder = null;
		if ("prescription".equals(type)) {
			huameiOrder = huameiOrderService.getById(Long.valueOf(refundDTO.getId()));
			prescriptionOne = prescriptionService.getById(huameiOrder.getPrescriptionId());
			if(ConstantUtil.PRESCRIPTION_ORDER_STATUS_FIFTEEN == prescriptionOne.getOrderStatus()){
				return Result.error("退款中");
			}
			if(ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_DISPENSING == prescriptionOne.getExpressStatus()){
				return Result.error("物流已发出");
			}
			if(ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_SEND_BACK == prescriptionOne.getExpressStatus()){
				return Result.error("订单已撤回");
			}
			if(ConstantUtil.PRESCRIPTION_ORDER_STATUS_REFUND== huameiOrder.getStatus()){
				return Result.error("已退款");
			} else if(ConstantUtil.PRESCRIPTION_ORDER_STATUS_UNPAID== huameiOrder.getStatus()){
				return Result.error("未支付");
			}
			transactionId = huameiOrder.getTransactionNo();
			totalAmount = huameiOrder.getTotalAmount();
			totalDiscount = huameiOrder.getTotalDiscount();
			id = String.valueOf(huameiOrder.getId());
		} else if ("shop".equals(type)) {
			shopOrder = shopOrderService.getById(refundDTO.getId());
			if(ConstantUtil.PRESCRIPTION_ORDER_STATUS_REFUND== shopOrder.getStatus()){
				return Result.error("已退款");
			} else if(ConstantUtil.PRESCRIPTION_ORDER_STATUS_UNPAID== shopOrder.getStatus()){
				return Result.error("未支付");
			} else if(ShopOrder.STATUS_FIFTEEN == shopOrder.getStatus()){
				return Result.error("退款中");
			}
			transactionId = shopOrder.getTransactionNo();
			totalAmount = shopOrder.getTotalAmount();
			totalDiscount = shopOrder.getTotalDiscount();
			id = String.valueOf(shopOrder.getId());
		}
		if(RefundDTO.OPERATION_IDENTIFIER_TWO.equals(refundDTO.getOperationIdentifier())){
			afterSaleRecord.setType("商家主动退款");
			afterSaleRecord.setRefundReason(refundDTO.getRefundReason());
			if(RefundDTO.REFUND_METHOD_OFFLINE.equals(refundDTO.getRefundMethod())){
				afterSaleRecord.setRefundChannel("线下退款");
			} else {
				afterSaleRecord.setRefundChannel("线上退款");
			}
		} else {
			afterSaleRecord.setType("用户主动取消");
			afterSaleRecord.setRefundReason(StringUtil.isBlank(refundDTO.getRefundReason()) ? "用户主动取消订单" : refundDTO.getRefundReason());
			afterSaleRecord.setRefundChannel("线上退款");
		}
		afterSaleRecord.setAmount(totalAmount);
		afterSaleRecord.setReimbursementAmount(totalDiscount);
		afterSaleRecord.setRefundTime(new Date());
		afterSaleRecord.setOperator(realName);
		afterSaleRecord.setBusinessId(id);
		//等于0直接调用 或者 线下退款 - 恢复权益接口
		if (totalAmount.compareTo(BigDecimal.ZERO) == 0 || RefundDTO.REFUND_METHOD_OFFLINE.equals(refundDTO.getRefundMethod())) {
			this.zeroOnlineRefundLogic(id,type);
			afterSaleRecordService.save(afterSaleRecord);
			return Result.OK();
		}

		//叮当药房-退款逻辑
		if ("prescription".equals(type)) {
			if (prescriptionOne.getMedicalSource() == CodexBase.SOURCE_DINGDANG) {
				DdkyBaseResponse<String> ddkyBaseResponse = dingDangClient.orderCancel(String.valueOf(huameiOrder.getId()));
				if (ddkyBaseResponse.isSuccess()) {
					this.zeroOnlineRefundLogic(id,type);
					afterSaleRecordService.save(afterSaleRecord);
					return Result.OK();
				} else {
					return Result.error("退款失败请联系客服");
				}
			} else if (prescriptionOne.getMedicalSource() == CodexBase.SOURCE_YF) {
				String resp = yfClient.cancelByPlatformTradCode(String.valueOf(huameiOrder.getId()));
				if(StringUtils.isBlank(resp)){
					this.zeroOnlineRefundLogic(id,type);
					afterSaleRecordService.save(afterSaleRecord);
					return Result.OK();
				} else {
					return Result.error("退款失败请联系客服");
				}
			}
		} else if ("shop".equals(type)) {
			if(shopOrder.getPharmacy() == CodexBase.SOURCE_DINGDANG){
				DdkyBaseResponse<String> ddkyBaseResponse = dingDangClient.orderCancel(String.valueOf(shopOrder.getId()));
				if (ddkyBaseResponse.isSuccess()) {
					this.zeroOnlineRefundLogic(id,type);
					afterSaleRecordService.save(afterSaleRecord);
					return Result.OK();
				} else {
					return Result.error("退款失败请联系客服");
				}
			} else if(shopOrder.getPharmacy() == CodexBase.SOURCE_YF){
				String resp = yfClient.cancelByPlatformTradCode(String.valueOf(shopOrder.getId() + shopOrder.getId() + shopOrder.getId()));
				if(StringUtils.isBlank(resp)){
					this.zeroOnlineRefundLogic(id,type);
					afterSaleRecordService.save(afterSaleRecord);
					return Result.OK();
				} else {
					return Result.error("退款失败请联系客服");
				}
			}
		}
		WxPayRefundRequest wxPayRefundRequest = new WxPayRefundRequest();
		wxPayRefundRequest.setTransactionId(transactionId);
		wxPayRefundRequest.setOutRefundNo(String.valueOf(System.currentTimeMillis()));
		int totalFee = totalAmount.multiply(new BigDecimal("100")).intValue();
		wxPayRefundRequest.setTotalFee(totalFee);
		wxPayRefundRequest.setRefundFee(totalFee);
		wxPayRefundRequest.setNotifyUrl(wechatPayConfig.getOnlineRefundNotifyUrl() + "/" + type);
		try {
			Pharmacy pharmacy = pharmacyService.getQianbs();
			WxPayRefundResult refund = wxPayService(pharmacy).refundV2(wxPayRefundRequest);
			log.info("WxPayRefundResult:{}", JSON.toJSONString(refund));
			if ("SUCCESS".equals(refund.getReturnCode())) {
				if ("prescription".equals(type)) {
					HuameiOrder order = huameiOrderService.getById(Long.valueOf(refundDTO.getId()));
					Prescription prescription = prescriptionService.getById(order.getPrescriptionId());
					prescription.setOrderStatus(ConstantUtil.PRESCRIPTION_ORDER_STATUS_FIFTEEN);
					prescriptionService.updateById(prescription);
					order.setStatus(ConstantUtil.PRESCRIPTION_ORDER_STATUS_FIFTEEN);
					huameiOrderService.updateById(order);
				} else if ("shop".equals(type)) {
					ShopOrder order = shopOrderService.getById(refundDTO.getId());
					order.setStatus(ShopOrder.STATUS_FIFTEEN);
					shopOrderService.updateById(order);
				}
				afterSaleRecordService.save(afterSaleRecord);
				return Result.OK();
			} else {
				return Result.error(refund.getReturnMsg());
			}
		} catch (WxPayException e) {
			e.printStackTrace();
			log.error("refund error: "+refundDTO.getId()+"/"+e.getMessage());
			return Result.error(e.getMessage());
		}
	}

    //0元退款具体逻辑
    public void zeroOnlineRefundLogic(String id, String type) {
        String source = null;
        Integer quanyiId = null;
        if ("prescription".equals(type)) {
            HuameiOrder order = huameiOrderService.getById(id);
            Prescription prescription = prescriptionService.getById(order.getPrescriptionId());
            QuoteInterrogation interrogation = quoteInterrogationService.getById(prescription.getInterrogationId());
            source = interrogation.getSource();
            prescription.setOrderStatus(ConstantUtil.PRESCRIPTION_ORDER_STATUS_REFUND);
            prescription.setRefundTime(new Date());
            prescriptionService.updateById(prescription);
            order.setStatus(ConstantUtil.PRESCRIPTION_ORDER_STATUS_REFUND);
            huameiOrderService.updateById(order);
            quanyiId = order.getDiscountId();
        } else if ("shop".equals(type)) {
            ShopOrder order = shopOrderService.getById(id);
            source = order.getSource();
            order.setStatus(ConstantUtil.PRESCRIPTION_ORDER_STATUS_REFUND);
            order.setRefundTime(new Date());
            shopOrderService.updateById(order);
            quanyiId = order.getDiscountId();
        }
        HuameiExpress huameiExpress = huameiExpressService.getOne(new LambdaQueryWrapper<HuameiExpress>()
                .eq(HuameiExpress::getOrderId, id)
                .eq(HuameiExpress::getDelivery, "京东"));
        if(huameiExpress != null) {
            // 京东下单并订阅轨迹
            ExpressConfig jdExpressConfig = expressConfigService.getJDConfig();
            CheckDTO checkDTO = new CheckDTO();
            checkDTO.setWaybillCode(huameiExpress.getDeliveryWaybillCode());
            checkDTO.setOrderCode(huameiExpress.getDeliveryOrderCode());
            checkDTO.setOrderOrigin(JDConstant.ORDER_ORIGIN);
            checkDTO.setCustomerCode(JDConstant.CUSTOMER_CODE);
            checkDTO.setCancelReason("发起退款");
            checkDTO.setCancelReasonCode(JDConstant.CANCEL_ONE);
            checkDTO.setCancelType(JDConstant.CANCEL_TYPE);
            JSONObject createJDOrderResult = jdClient.cancel(jdExpressConfig, checkDTO);
            log.info("京东下单并订阅轨迹取消返回：{}", JSON.toJSONString(createJDOrderResult));
            if ("prescription".equals(type)) {
                HuameiOrder order = huameiOrderService.getById(id);
                Prescription prescription = prescriptionService.getById(order.getPrescriptionId());
                prescription.setExpressStatus(ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_SEND_BACK);
                prescriptionService.updateById(prescription);
            }
        }
        if (pharmacyChannelConfigService.getByChannelBoolean(source)) {
            if(quanyiId != null) {
                businessSystemClient.returnOfRights(quanyiId);
            }
        }
    }

    //非0元退款具体逻辑
    public void onlineRefundLogic( String transactionNo, String type) {
        log.info("非0元退款退款具体逻辑：{}",transactionNo,type);
        String source = null;
        String id = null;
        Integer quanyiId = null;
        if ("prescription".equals(type)) {
            List<HuameiOrder> orders = huameiOrderService.list(new LambdaQueryWrapper<HuameiOrder>()
                    .eq(HuameiOrder::getTransactionNo, transactionNo));
            HuameiOrder order = orders.get(0);
            Prescription prescription = prescriptionService.getById(order.getPrescriptionId());
            QuoteInterrogation interrogation = quoteInterrogationService.getById(prescription.getInterrogationId());
            source = interrogation.getSource();
            id = String.valueOf(order.getId());
            prescription.setOrderStatus(ConstantUtil.PRESCRIPTION_ORDER_STATUS_REFUND);
            prescription.setRefundTime(new Date());
            prescriptionService.updateById(prescription);
            order.setStatus(ConstantUtil.PRESCRIPTION_ORDER_STATUS_REFUND);
            huameiOrderService.updateById(order);
            quanyiId = order.getDiscountId();
        } else if ("shop".equals(type)) {
            List<ShopOrder> orders = shopOrderService.list(new LambdaQueryWrapper<ShopOrder>()
                    .eq(ShopOrder::getTransactionNo, transactionNo));
            ShopOrder order = orders.get(0);
            source = order.getSource();
            id = String.valueOf(order.getId());
            order.setStatus(ConstantUtil.PRESCRIPTION_ORDER_STATUS_REFUND);
            order.setRefundTime(new Date());
            shopOrderService.updateById(order);
            quanyiId = order.getDiscountId();
        }

        HuameiExpress huameiExpress = huameiExpressService.getOne(new LambdaQueryWrapper<HuameiExpress>()
                .eq(HuameiExpress::getOrderId, id)
                .eq(HuameiExpress::getDelivery, "京东"));
        if(huameiExpress != null) {
            // 京东下单并订阅轨迹
            ExpressConfig jdExpressConfig = expressConfigService.getJDConfig();
            CheckDTO checkDTO = new CheckDTO();
            checkDTO.setWaybillCode(huameiExpress.getDeliveryWaybillCode());
            checkDTO.setOrderCode(huameiExpress.getDeliveryOrderCode());
            checkDTO.setOrderOrigin(JDConstant.ORDER_ORIGIN);
            checkDTO.setCustomerCode(JDConstant.CUSTOMER_CODE);
            checkDTO.setCancelReason("发起退款");
            checkDTO.setCancelReasonCode(JDConstant.CANCEL_ONE);
            checkDTO.setCancelType(JDConstant.CANCEL_TYPE);
            JSONObject createJDOrderResult = jdClient.cancel(jdExpressConfig, checkDTO);
            log.info("京东下单并订阅轨迹取消返回：{}", JSON.toJSONString(createJDOrderResult));
            if ("prescription".equals(type)) {
                List<HuameiOrder> orders = huameiOrderService.list(new LambdaQueryWrapper<HuameiOrder>()
                        .eq(HuameiOrder::getTransactionNo, transactionNo));
                HuameiOrder order = orders.get(0);
                Prescription prescription = prescriptionService.getById(order.getPrescriptionId());
                prescription.setExpressStatus(ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_SEND_BACK);
                prescriptionService.updateById(prescription);
            }
        }
        if (pharmacyChannelConfigService.getByChannelBoolean(source)) {
            //门诊保险逻辑
            if(quanyiId != null) {
                businessSystemClient.returnOfRights(quanyiId);
            }
        }
    }

    public Result<?> taiKangRefund(String taiKangOrder) {
        log.info("taiKangOrder:{}", JSON.toJSONString(taiKangOrder));
        List<TaiKangPayOrder> list = taiKangPayOrderService.list(
                new LambdaQueryWrapper<TaiKangPayOrder>()
                        .eq(TaiKangPayOrder::getTaiKangOrder, taiKangOrder));
        log.info("taikangPayOrderlist:{}", JSON.toJSONString(list));
		TaiKangPayOrder taiKangPayOrder = null;
		for (TaiKangPayOrder taiKang : list) {
			if (StringUtil.isNotBlank(taiKang.getOutTradeNo())){
				taiKangPayOrder = taiKang;
				break;
			}
		}
        log.info("taikangPayOrder:{}", JSON.toJSONString(taiKangPayOrder));
        if (taiKangPayOrder == null) {
            return Result.error("未找到订单，退款接口错误，请联系开发人员");
        }
        WxPayRefundRequest wxPayRefundRequest = new WxPayRefundRequest();

//        wxPayRefundRequest.setTransactionId(interrogation.getOrderNo());
        wxPayRefundRequest.setOutRefundNo(String.valueOf(System.currentTimeMillis()));
        wxPayRefundRequest.setTotalFee(taiKangPayOrder.getPayMoney().intValue());
        wxPayRefundRequest.setRefundFee(taiKangPayOrder.getPayMoney().intValue());
        wxPayRefundRequest.setNotifyUrl(wechatPayConfig.getTaiKangRefundNotifyUrl());
//        wxPayRefundRequest.setOutTradeNo(taiKangPayOrder.getOutTradeNo());
        wxPayRefundRequest.setTransactionId(taiKangPayOrder.getOutTradeNo());
        try {
            WxPayRefundResult refund = wxPayService(null).refundV2(wxPayRefundRequest);
            log.info("WxPayRefundResult:{}", JSON.toJSONString(refund));
            if ("SUCCESS".equals(refund.getReturnCode())) {
                taiKangPayOrder.setStatus(4);
                taiKangPayOrderService.updateById(taiKangPayOrder);
                return Result.OK();
            } else {
                return Result.error(refund.getReturnMsg());
            }
        } catch (WxPayException e) {
            e.printStackTrace();
            log.error("TaiKangPayRefund error:/"+e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    public void taiKangRefundNotifyUrl(WxPayRefundNotifyResult.ReqInfo reqInfo) {
        TaiKangPayOrder taiKangPayOrder = taiKangPayOrderService.getOne(
                new LambdaQueryWrapper<TaiKangPayOrder>()
                        .eq(TaiKangPayOrder::getOutTradeNo, reqInfo.getTransactionId()));
        if(ObjectUtil.isEmpty(taiKangPayOrder)){
            log.error("退款回传错误,未找到数据。{}",JSONObject.toJSONString(reqInfo));
        }
        taiKangPayOrder.setRefundTime(new Date());
        taiKangPayOrder.setOutRefundNo(reqInfo.getOutRefundNo());
        taiKangPayOrder.setStatus(2);
        taiKangPayOrderService.updateById(taiKangPayOrder);

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("taiKangOrder", taiKangPayOrder.getTaiKangOrder());
        jsonObject.put("outRefundNo", reqInfo.getOutRefundNo());

        JSONObject post = HttpUtil.post(taiKangPayConfig.getRefundCallback(), jsonObject.toJSONString());
        log.info("post:{}", post);
    }

	/**
	 * AIA退款
	 */
	public Result<?> feeRefund(HuameiOrder huameiOrder) {
		Prescription prescription = prescriptionService.getById(huameiOrder.getPrescriptionId());
		Pharmacy pharmacy = pharmacyService.getBySource(prescription.getMedicalSource());
		WxPayRefundRequest wxPayRefundRequest = new WxPayRefundRequest();
		wxPayRefundRequest.setTransactionId(huameiOrder.getFeeTransactionNo());
		wxPayRefundRequest.setOutRefundNo(String.valueOf(System.currentTimeMillis()));
		int totalFee = huameiOrder.getCommissionFee().multiply(new BigDecimal("100")).intValue();
		wxPayRefundRequest.setTotalFee(totalFee);
		wxPayRefundRequest.setRefundFee(totalFee);
		wxPayRefundRequest.setNotifyUrl(wechatPayConfig.getRefundFeeNotifyUrl()+ "/" + pharmacy.getSource());
		try {
			WxPayRefundResult refund = wxPayService(null).refundV2(wxPayRefundRequest);
			log.info("feeRefund:{}", JSON.toJSONString(refund));
			if ("SUCCESS".equals(refund.getReturnCode())) {
				return Result.OK();
			} else {
				return Result.error(refund.getReturnMsg());
			}
		} catch (WxPayException e) {
			e.printStackTrace();
			log.error("refund error: "+huameiOrder.getId()+"/"+e.getMessage());
			return Result.error(e.getMessage());
		}
	}

}
