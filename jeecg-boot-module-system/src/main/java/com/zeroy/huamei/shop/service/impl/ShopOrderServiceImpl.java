package com.zeroy.huamei.shop.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.common.TencentApiUtil;
import com.zeroy.huamei.exception.PharmaceuticalsException;
import com.zeroy.huamei.hospital.address.entity.PersonAddress;
import com.zeroy.huamei.hospital.address.service.IPersonAddressService;
import com.zeroy.huamei.hospital.afterSaleRecord.entity.AfterSaleRecord;
import com.zeroy.huamei.hospital.afterSaleRecord.service.AfterSaleRecordServiceImpl;
import com.zeroy.huamei.hospital.api.weiBao.dto.PayNotifyDTO;
import com.zeroy.huamei.hospital.api.yaoFangWang.resp.HhzkCommonResponse;
import com.zeroy.huamei.hospital.api.yaoFangWang.result.GetLogisticsResult;
import com.zeroy.huamei.hospital.api.yaoFangWang.util.HhzkMockDataGenerator;
import com.zeroy.huamei.hospital.api.yifeng.dto.PharmacyDataDTO;
import com.zeroy.huamei.hospital.codex.entity.*;
import com.zeroy.huamei.hospital.codex.mapper.CodexDingDangMapper;
import com.zeroy.huamei.hospital.codex.service.*;
import com.zeroy.huamei.hospital.doctor.service.MedicinalService;
import com.zeroy.huamei.hospital.express.entity.ExpressConfig;
import com.zeroy.huamei.hospital.express.entity.HuameiExpress;
import com.zeroy.huamei.hospital.express.entity.HuameiExpressDetail;
import com.zeroy.huamei.hospital.express.service.ExpressConfigServiceImpl;
import com.zeroy.huamei.hospital.express.service.HuameiExpressDetailServiceImpl;
import com.zeroy.huamei.hospital.express.service.HuameiExpressServiceImpl;
import com.zeroy.huamei.hospital.express.vo.HuameiExpressDetailVO;
import com.zeroy.huamei.hospital.familyfiles.dto.InsuranceCalcRequestDTO;
import com.zeroy.huamei.hospital.familyfiles.dto.InsuranceCalcResponseDTO;
import com.zeroy.huamei.hospital.pharmacy.entity.Pharmacy;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyChannelConfig;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyMenu;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyChannelConfigService;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyMenuService;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyService;
import com.zeroy.huamei.hospital.prescription.vo.LogisticsTrajectoryVO;
import com.zeroy.huamei.hospital.rpc.business.dto.ZhongYouCallBackDTO;
import com.zeroy.huamei.hospital.rpc.business.dto.cheZhuPuZi.CheZhuPuZiOrderDTO;
import com.zeroy.huamei.hospital.rpc.business.dto.yaoAnKang.YaoAnKangOrderDTO;
import com.zeroy.huamei.hospital.rpc.business.service.IBusinessSystemClient;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.req.ShopLocationQueryRequest;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.req.ShopProductDeliverQueryRequest;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.DdkyBaseResponse;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.ShopLocationQueryResponse;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.ShopProductDeliverQueryResponse;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.ShopProductListQueryResponse;
import com.zeroy.huamei.hospital.rpc.dingdang.service.DdkyShopApiService;
import com.zeroy.huamei.hospital.rpc.jingDong.JDClient;
import com.zeroy.huamei.hospital.rpc.jingDong.util.JDConstant;
import com.zeroy.huamei.hospital.rpc.nuanWa.NuanWaClient;
import com.zeroy.huamei.hospital.rpc.nuanWa.dto.BizContentDTO;
import com.zeroy.huamei.hospital.rpc.webao.WeiBaoClient;
import com.zeroy.huamei.hospital.rpc.webao.dto.req.WeiBaoCreateOrderDTO;
import com.zeroy.huamei.hospital.rpc.webao.dto.resp.WeiBaoCreateOrderRespDTO;
import com.zeroy.huamei.hospital.rpc.webao.dto.resp.WeiBaoShopRespDTO;
import com.zeroy.huamei.hospital.rpc.webao.dto.sub.DeliveryAddressDTO;
import com.zeroy.huamei.hospital.rpc.yifeng.YfClient;
import com.zeroy.huamei.hospital.swkExpressDetail.entity.SwkExpressDetail;
import com.zeroy.huamei.hospital.swkExpressDetail.service.SwkExpressDetailService;
import com.zeroy.huamei.hospital.thirdParty.Channel;
import com.zeroy.huamei.hospital.thirdParty.dingdang.entity.DingDangShop;
import com.zeroy.huamei.hospital.thirdParty.dingdang.service.DingDangShopService;
import com.zeroy.huamei.hospital.thirdParty.nuanwa.entity.NuanWaReimbursement;
import com.zeroy.huamei.hospital.thirdParty.nuanwa.service.INuanWaReimbursementService;
import com.zeroy.huamei.hospital.thirdParty.weibao.entity.WeibaoExpressDetail;
import com.zeroy.huamei.hospital.thirdParty.weibao.entity.WeibaoOrder;
import com.zeroy.huamei.hospital.thirdParty.weibao.entity.WeibaoShop;
import com.zeroy.huamei.hospital.thirdParty.weibao.service.IWeibaoExpressDetailService;
import com.zeroy.huamei.hospital.thirdParty.weibao.service.IWeibaoOrderService;
import com.zeroy.huamei.hospital.thirdParty.weibao.service.IWeibaoShopService;
import com.zeroy.huamei.hospital.thirdParty.yifeng.entity.YfExpressDetail;
import com.zeroy.huamei.hospital.thirdParty.yifeng.entity.YfExpressDetailRealTime;
import com.zeroy.huamei.hospital.thirdParty.yifeng.entity.YfShop;
import com.zeroy.huamei.hospital.thirdParty.yifeng.service.IYfExpressDetailRealTimeService;
import com.zeroy.huamei.hospital.thirdParty.yifeng.service.IYfExpressDetailService;
import com.zeroy.huamei.hospital.thirdParty.yifeng.service.YfShopService;
import com.zeroy.huamei.hospital.thirdParty.yifeng.util.DistanceUtil;
import com.zeroy.huamei.hospital.zeroyTelephoneMaintenance.service.ITelephoneMaintenanceService;
import com.zeroy.huamei.shop.dto.*;
import com.zeroy.huamei.shop.entity.OrderAddress;
import com.zeroy.huamei.shop.entity.OrderGoods;
import com.zeroy.huamei.shop.entity.ShopOrder;
import com.zeroy.huamei.shop.mapper.ShopOrderMapper;
import com.zeroy.huamei.shop.query.ShopOrderQuery;
import com.zeroy.huamei.shop.query.SwkDataQuery;
import com.zeroy.huamei.shop.service.IOrderAddressService;
import com.zeroy.huamei.shop.service.IOrderGoodsService;
import com.zeroy.huamei.shop.service.IShopOrderService;
import com.zeroy.huamei.shop.vo.ShopOrderDetailVO;
import com.zeroy.huamei.shop.vo.ShopOrderListVO;
import com.zeroy.huamei.shop.vo.ShopOrderPageVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@DS("hmService")
@Slf4j
public class ShopOrderServiceImpl extends ServiceImpl<ShopOrderMapper, ShopOrder> implements IShopOrderService {

    private final ExpressConfigServiceImpl expressConfigService;
    private final HuameiExpressServiceImpl huameiExpressService;
    private final HuameiExpressDetailServiceImpl huameiExpressDetailService;
    private final IBusinessSystemClient businessSystemClient;
    private final ICodexBaseService codexBaseService;
    private final ICodexQianbsService codexQianbsService;
    private final ICodexYaoFangWangService codexYaoFangWangService;
    @Autowired
    @Lazy
    private ICodexWeibaoService codexWeibaoService;
    private final ICodexWeibaoTempService codexWeibaoTempService;
    private final INuanWaReimbursementService nuanWaReimbursementService;
    private final IOrderAddressService orderAddressService;
    private final IOrderGoodsService orderGoodsService;
    private final IPersonAddressService personAddressService;
    private final IPharmacyChannelConfigService pharmacyChannelConfigService;
    private final IPharmacyMenuService pharmacyMenuService;
    private final IPharmacyService pharmacyService;
    private final ITelephoneMaintenanceService telephoneMaintenanceService;
    private final IWeibaoOrderService weibaoOrderService;
    private final JDClient jdClient;
    private final NuanWaClient nuanWaClient;
    private final WeiBaoClient weiBaoClient;
    private final IWeibaoShopService weibaoShopService;
    private final ICodexWeibaoAggregateService codexWeibaoAggregateService;
    @Autowired
    @Lazy
    private ICodexYfService iCodexYfService;
    private final YfShopService yfShopService;
    private final YfClient yfClient;
    private final IYfExpressDetailRealTimeService iYfExpressDetailRealTimeService;
    private final IWeibaoExpressDetailService iWeibaoExpressDetailService;
    private final ICodexShuWeiKangService codexShuWeiKangService;
    @Autowired
    @Lazy
    private SwkExpressDetailService swkExpressDetailService;
    private final HhzkMockDataGenerator hhzkMockDataGenerator;

    private final DingDangShopService dingDangShopService;
    private final ICodexDingDangService iCodexDingDangService;

    private final DdkyShopApiService ddkyShopApiService;
    private final CodexDingDangMapper codexDingDangMapper;
    private final MedicinalService medicinalService;
    private final AfterSaleRecordServiceImpl afterSaleRecordService;
    private final IYfExpressDetailService yfExpressDetailService;
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer createOrder(CreateOrderDTO orderDTO, Long personId) throws Exception {
        ShopOrder order = new ShopOrder(personId);
        if (StrUtil.isNotBlank(orderDTO.getSource())) {
            order.setSource(orderDTO.getSource());
            order.setThirdPartyId(orderDTO.getThirdPartyId());
        } else {
            order.setSource(Channel.HHZK_OUTPATIENT_SERVICE.getCode());
        }
        this.save(order);

        PharmacyChannelConfig config = pharmacyChannelConfigService.getByChannel(orderDTO.getSource());
        BigDecimal goodsTotalAmount = BigDecimal.ZERO;
        BigDecimal originalAmount = BigDecimal.ZERO;
        List<OrderGoods> goodsList = new ArrayList<>();
        if (orderDTO.getMerchantId() == null) {
            Pharmacy pharmacy = pharmacyService.getById(orderDTO.getShopId());
            order.setPharmacy(pharmacy.getSource());
            if (pharmacy.getSource() == CodexBase.SOURCE_QIANBS) {
                // 仟佰岁药房只有快递
                order.setDeliveryType(ShopOrder.DELIVERY_TYPE_EXPRESS);
                PharmacyMenu menu = pharmacyMenuService.getByConfigAndPharmacyId(config, pharmacy.getId());

                for (OrderGoodsDTO good : orderDTO.getGoods()) {
                    CodexQianbs codexQianbs = codexQianbsService.getAllInfoById(good.getId());
                    // 校验是否处方药
                    if (codexQianbs.getIsPrescription()) {
                        throw new Exception("您的清单中包含处方药，需由医生开具处方后购药");
                    }
                    // 保存订单商品
                    OrderGoods goods = new OrderGoods(codexQianbs);
                    // 如果配置了需要展示划线价，则设置划线价
                    if (config != null && config.getShowOriginalPrice()) {
                        goods.setOriginalPrice(goods.getGoodsPrice());
                        goods.setGoodsPrice(goods.getGoodsPrice().multiply(new BigDecimal(menu.getDiscount())).divide(new BigDecimal("100"), 2, RoundingMode.DOWN));
                    } else {
                        goods.setGoodsPrice(goods.getGoodsPrice().multiply(new BigDecimal(menu.getDiscount())).divide(new BigDecimal("100"), 2, RoundingMode.DOWN));
                    }
                    goods.setOrderId(order.getId());
                    goods.setCount(good.getCount());
                    goodsList.add(goods);
                    originalAmount = originalAmount.add(goods.calcOriginalPrice());
                    goodsTotalAmount = goodsTotalAmount.add(goods.getTotalPrice());
                }
            } else if (pharmacy.getSource() == CodexBase.SOURCE_YAOFANGWANG) {
                // 药房网只有快递
                order.setDeliveryType(ShopOrder.DELIVERY_TYPE_EXPRESS);
                PharmacyMenu menu = pharmacyMenuService.getByConfigAndPharmacyId(config, pharmacy.getId());

                for (OrderGoodsDTO good : orderDTO.getGoods()) {
                    CodexYaoFangWang codexYaoFangWang = codexYaoFangWangService.getAllInfoById(good.getId());
                    // 校验是否处方药
                    if (codexYaoFangWang.getIsPrescription()) {
                        throw new Exception("您的清单中包含处方药，需由医生开具处方后购药");
                    }
                    // 保存订单商品
                    OrderGoods goods = new OrderGoods(codexYaoFangWang);
                    // 如果配置了需要展示划线价，则设置划线价
                    if (config != null && config.getShowOriginalPrice()) {
                        goods.setOriginalPrice(goods.getGoodsPrice());
                        goods.setGoodsPrice(goods.getGoodsPrice().multiply(new BigDecimal(menu.getDiscount())).divide(new BigDecimal("100"), 2, RoundingMode.DOWN));
                    } else {
                        goods.setGoodsPrice(goods.getGoodsPrice().multiply(new BigDecimal(menu.getDiscount())).divide(new BigDecimal("100"), 2, RoundingMode.DOWN));
                    }
                    goods.setOrderId(order.getId());
                    goods.setCount(good.getCount());
                    goodsList.add(goods);
                    originalAmount = originalAmount.add(goods.calcOriginalPrice());
                    goodsTotalAmount = goodsTotalAmount.add(goods.getTotalPrice());
                }
            } else if (pharmacy.getSource() == CodexBase.SOURCE_WEIBAO_AGGREGATE) {
                // 微保聚合同城
                order.setDeliveryType(ShopOrder.DELIVERY_TYPE_O2O);
                PharmacyMenu menu = pharmacyMenuService.getByConfigAndPharmacyId(config, pharmacy.getId());

                for (OrderGoodsDTO good : orderDTO.getGoods()) {
                    CodexWeibaoAggregate codexWeibaoAggregate = codexWeibaoAggregateService.getAllInfoById(Long.parseLong(good.getId()));
                    // 校验是否处方药
                    if (codexWeibaoAggregate.getIsPrescription()) {
                        throw new Exception("您的清单中包含处方药，需由医生开具处方后购药");
                    }
                    // 保存订单商品
                    OrderGoods goods = new OrderGoods(codexWeibaoAggregate);
                    // 如果配置了需要展示划线价，则设置划线价
                    if (config != null && config.getShowOriginalPrice()) {
                        goods.setOriginalPrice(goods.getGoodsPrice());
                        goods.setGoodsPrice(goods.getGoodsPrice().multiply(new BigDecimal(menu.getDiscount())).divide(new BigDecimal("100"), 2, RoundingMode.DOWN));
                    } else {
                        goods.setGoodsPrice(goods.getGoodsPrice().multiply(new BigDecimal(menu.getDiscount())).divide(new BigDecimal("100"), 2, RoundingMode.DOWN));
                    }
                    goods.setOrderId(order.getId());
                    goods.setCount(good.getCount());
                    goodsList.add(goods);
                    originalAmount = originalAmount.add(goods.calcOriginalPrice());
                    goodsTotalAmount = goodsTotalAmount.add(goods.getTotalPrice());
                }
            }  else if (pharmacy.getSource() == CodexBase.SOURCE_SHUWEIKANG) {
                // 数维康药房
                order.setDeliveryType(ShopOrder.DELIVERY_TYPE_EXPRESS);
                PharmacyMenu menu = pharmacyMenuService.getByConfigAndPharmacyId(config, pharmacy.getId());

                for (OrderGoodsDTO good : orderDTO.getGoods()) {
                    CodexShuWeiKang codexShuWeiKang = codexShuWeiKangService.getAllInfoById(Long.parseLong(good.getId()));
                    // 校验是否处方药
                    if (codexShuWeiKang.getIsPrescription()) {
                        throw new Exception("您的清单中包含处方药，需由医生开具处方后购药");
                    }
                    // 保存订单商品
                    OrderGoods goods = new OrderGoods(codexShuWeiKang);
                    // 如果配置了需要展示划线价，则设置划线价
                    if (config != null && config.getShowOriginalPrice()) {
                        goods.setOriginalPrice(goods.getGoodsPrice());
                        goods.setGoodsPrice(goods.getGoodsPrice().multiply(new BigDecimal(menu.getDiscount())).divide(new BigDecimal("100"), 2, RoundingMode.DOWN));
                    } else {
                        goods.setGoodsPrice(goods.getGoodsPrice().multiply(new BigDecimal(menu.getDiscount())).divide(new BigDecimal("100"), 2, RoundingMode.DOWN));
                    }
                    goods.setOrderId(order.getId());
                    goods.setCount(good.getCount());
                    goodsList.add(goods);
                    originalAmount = originalAmount.add(goods.calcOriginalPrice());
                    goodsTotalAmount = goodsTotalAmount.add(goods.getTotalPrice());
                }
            } else {
                throw new Exception("尚未配置该药房商城功能");
            }
        } else {
            Pharmacy pharmacy = pharmacyService.getById(orderDTO.getShopId());
            if (pharmacy != null && pharmacy.getSource() == CodexBase.SOURCE_YF) {
                // 益丰同城
                order.setPharmacy(pharmacy.getSource());
                order.setDeliveryType(ShopOrder.DELIVERY_TYPE_O2O);
                PharmacyMenu menu = pharmacyMenuService.getByConfigAndPharmacyId(config, pharmacy.getId());
                for (OrderGoodsDTO good : orderDTO.getGoods()) {
                    CodexYf codexYf = iCodexYfService.getAllInfoById(Long.valueOf(good.getId()));
                    // 校验是否处方药
                    if (codexYf.getIsPrescription()) {
                        throw new Exception("您的清单中包含处方药，需由医生开具处方后购药");
                    }
                    //远程调用益丰-药品价格信息
                    ArrayList<String> yfList = new ArrayList<>();
                    yfList.add(codexYf.getCode());
                    List<PharmacyDataDTO> pharmacyDataDTOS = yfClient.fetchPharmacyData(Long.valueOf(orderDTO.getMerchantId()),yfList);
                    PharmacyDataDTO pharmacyDataDTO = null;
                    if(pharmacyDataDTOS.size() > 0 ){
                        pharmacyDataDTO = pharmacyDataDTOS.get(0);
                        // 过滤本地数据只保留与远程数据匹配的记录，并更新价格字段
                        if(codexYf.getCode().equals(pharmacyDataDTO.getCode())){
                            codexYf.setPrice(new BigDecimal(pharmacyDataDTO.getPrice()));
                            codexYf.setStock(new BigDecimal(pharmacyDataDTO.getStock()));
                            codexYf.setMerchantId(orderDTO.getMerchantId());
                        } else {
                            throw new Exception(codexYf.getChineseName() + "库存不足");
                        }
                    } else {
                        throw new Exception(codexYf.getChineseName() + "库存不足");
                    }
                    // 保存订单商品
                    OrderGoods goods = new OrderGoods(codexYf);
                    // 如果配置了需要展示划线价，则设置划线价
                    if (config != null && config.getShowOriginalPrice()) {
                        goods.setOriginalPrice(goods.getGoodsPrice());
                        goods.setGoodsPrice(goods.getGoodsPrice().multiply(new BigDecimal(menu.getDiscount())).divide(new BigDecimal("100"), 2, RoundingMode.DOWN));
                    } else {
                        goods.setGoodsPrice(goods.getGoodsPrice().multiply(new BigDecimal(menu.getDiscount())).divide(new BigDecimal("100"), 2, RoundingMode.DOWN));
                    }
                    goods.setOrderId(order.getId());
                    goods.setCount(good.getCount());
                    goodsList.add(goods);
                    originalAmount = originalAmount.add(goods.calcOriginalPrice());
                    goodsTotalAmount = goodsTotalAmount.add(goods.getTotalPrice());
                }
            } else if (pharmacy != null && pharmacy.getSource() == CodexBase.SOURCE_DINGDANG) {
                // 叮当
                order.setPharmacy(pharmacy.getSource());
                DingDangShop shop =dingDangShopService.getByShopId(Long.valueOf(orderDTO.getMerchantId()));
                String shopType = shop.getShopType();    //1为o2o2为b2c
                if ("2".equals(shopType)) {
                    order.setDeliveryType(ShopOrder.DELIVERY_TYPE_EXPRESS);
                } else if ("1".equals(shopType)) {
                    order.setDeliveryType(ShopOrder.DELIVERY_TYPE_O2O);
                }
                PharmacyMenu menu = pharmacyMenuService.getByConfigAndPharmacyId(config, pharmacy.getId());
                for (OrderGoodsDTO good : orderDTO.getGoods()) {
                    CodexDingDang codexDingDang = iCodexDingDangService.getByCodeAndMenuIdInformation(good.getId());
                    // 校验是否处方药
                    if (codexDingDang.getIsPrescription()) {
                        throw new Exception("您的清单中包含处方药，需由医生开具处方后购药");
                    }
                    codexDingDang.setMerchantId(orderDTO.getMerchantId());
                    ShopProductListQueryResponse.ProductInfo productInfo = medicinalService.calcDingDangPriceSkuIdrealTime(codexDingDang.getCode(), Long.valueOf(orderDTO.getMerchantId()));
                    log.info("京东价格更新：{},{}",productInfo.getSkuId(),productInfo.getPrice());
                    codexDingDang.setPrice(new BigDecimal(productInfo.getPrice())
                            .divide(new BigDecimal(100), 2, RoundingMode.HALF_UP));
                    // 保存订单商品
                    OrderGoods goods = new OrderGoods(codexDingDang);
                    // 如果配置了需要展示划线价，则设置划线价
                    if (config != null && config.getShowOriginalPrice()) {
                        goods.setOriginalPrice(goods.getGoodsPrice());
                        goods.setGoodsPrice(goods.getGoodsPrice().multiply(new BigDecimal(menu.getDiscount())).divide(new BigDecimal("100"), 2, RoundingMode.DOWN));
                    } else {
                        goods.setGoodsPrice(goods.getGoodsPrice().multiply(new BigDecimal(menu.getDiscount())).divide(new BigDecimal("100"), 2, RoundingMode.DOWN));
                    }
                    goods.setOrderId(order.getId());
                    goods.setCount(good.getCount());
                    goodsList.add(goods);
                    originalAmount = originalAmount.add(goods.calcOriginalPrice());
                    goodsTotalAmount = goodsTotalAmount.add(goods.getTotalPrice());
                }
            } else {
                order.setPharmacy(CodexBase.SOURCE_WEIBAO);
                Pharmacy weibao = pharmacyService.getWeibao();
                PharmacyMenu menu = pharmacyMenuService.getByConfigAndPharmacyId(config, weibao.getId());

                WeibaoShop shop = null;

                for (OrderGoodsDTO good : orderDTO.getGoods()) {
                    CodexWeibaoTemp temp = codexWeibaoTempService.getById(good.getId());
                    if (shop == null) {
                        shop = weibaoShopService.getByShopId(temp.getMerchantId(), temp.getShopId());
                    }
                    CodexWeibao codexWeibao = weiBaoClient.detail(
                            temp.getProductCode(),
                            (long) orderDTO.getMerchantId(),
                            orderDTO.getShopId(),
                            orderDTO.getSource());

                    // 校验是否处方药
                    if (codexWeibao.getIsPrescription()) {
                        throw new Exception("您的清单中包含处方药，需由医生开具处方后购药");
                    }
                    // 保存订单商品
                    OrderGoods goods = new OrderGoods(codexWeibao);
                    // 如果配置了需要展示划线价，则设置划线价
                    if (config != null && config.getShowOriginalPrice()) {
                        goods.setOriginalPrice(goods.getGoodsPrice());
                        goods.setGoodsPrice(goods.getGoodsPrice().multiply(new BigDecimal(menu.getDiscount())).divide(new BigDecimal("100"), 2, RoundingMode.DOWN));
                    } else {
                        goods.setGoodsPrice(goods.getGoodsPrice().multiply(new BigDecimal(menu.getDiscount())).divide(new BigDecimal("100"), 2, RoundingMode.DOWN));
                    }
                    goods.setOrderId(order.getId());
                    goods.setCount(good.getCount());
                    goodsList.add(goods);
                    originalAmount = originalAmount.add(goods.calcOriginalPrice());
                    goodsTotalAmount = goodsTotalAmount.add(goods.getTotalPrice());
                }
                // 微保药房有快递和同城
                order.setDeliveryType(shop.getShopType() == WeibaoShop.SHOP_TYPE_O2O ? ShopOrder.DELIVERY_TYPE_O2O : ShopOrder.DELIVERY_TYPE_EXPRESS);
            }
        }
        this.orderGoodsService.saveBatch(goodsList);

        order.setGoodsActualAmount(goodsTotalAmount);
        order.setGoodsAmount(goodsTotalAmount);
        order.setOriginalGoodsAmount(originalAmount);

        this.calcOrderDiscount(order);

        return order.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ShopOrderListVO orderList(Long personId) {
            List<ShopOrder> orders = this.list(
                new LambdaQueryWrapper<ShopOrder>()
                        .eq(ShopOrder::getPersonId, personId)
                        .ne(ShopOrder::getStatus, ShopOrder.STATUS_DISABLED)
                        .orderByDesc(ShopOrder::getCreateTime)
        );
        for (ShopOrder order : orders) {
            // 超时未支付
            if (order.overtimeUnpaid()) {
                order.setStatus(ShopOrder.STATUS_EXPIRE);
                this.updateById(order);
                //益丰无库存概念
                if(order.getPharmacy() != CodexBase.SOURCE_YF && order.getPharmacy() != CodexBase.SOURCE_YAOFANGWANG) {
                    // 恢复库存
                    List<OrderGoods> list = orderGoodsService.listByOrderId(order.getId());
                    for (OrderGoods goods : list) {
                        codexBaseService.recoverStock(goods.getBizId(), goods.getGoodsCount());
                    }
                }
            }
        }

        ShopOrderListVO orderList = new ShopOrderListVO(orders);
        for (ShopOrderListVO.ShopOrderCommonInfo shopOrderCommonInfo : orderList.getList()) {
            shopOrderCommonInfo.count = orderGoodsService.countGoods(shopOrderCommonInfo.id);
        }
        return orderList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ShopOrderDetailVO orderDetail(Integer orderId) throws Exception {

        // 1.查询订单
        ShopOrder order = this.getById(orderId);
        List<OrderGoods> goodsList = this.orderGoodsService.listByOrderId(order.getId());
        OrderAddress address = orderAddressService.getByOrderId(order.getId());

        String pharmacyName;
        if (CodexBase.SOURCE_QIANBS == order.getPharmacy()) {
            pharmacyName = "仟佰岁大药房";
        } else if (CodexBase.SOURCE_YAOFANGWANG == order.getPharmacy()) {
            pharmacyName = "药房网商城";
        }  else if (CodexBase.SOURCE_WEIBAO_AGGREGATE == order.getPharmacy()) {
            pharmacyName = "微保聚合同城药房";
        } else if (CodexBase.SOURCE_DINGDANG == order.getPharmacy()) {
            OrderGoods tmp = goodsList.get(0);
            CodexDingDang codexDingDang = codexDingDangMapper.selectOne(
                    new LambdaQueryWrapper<CodexDingDang>()
                            .eq(CodexDingDang::getBaseId, tmp.getBizId())
            );
            DingDangShop dingDangShop = dingDangShopService.getByShopId(Long.valueOf(codexDingDang.getShopId()));
            pharmacyName = dingDangShop.getName();
        } else if (CodexBase.SOURCE_YF == order.getPharmacy()) {
            pharmacyName = "益丰同城药房";
        } else if (CodexBase.SOURCE_SHUWEIKANG == order.getPharmacy()) {
            pharmacyName = "数维康-器械电子药房";
        } else {
            OrderGoods tmp = goodsList.get(0);
            CodexBase codexBase = codexBaseService.getById(tmp.getBizId());
            CodexWeibao codexWeibao = codexWeibaoService.getByBaseId(codexBase.getId());
            CodexWeibaoTemp weibaoTemp = codexWeibaoTempService.getByProductCode(codexWeibao.getProductCode());

            WeibaoShop weibaoShop = weibaoShopService.getByShopId(weibaoTemp.getMerchantId(), weibaoTemp.getShopId());
            pharmacyName = weibaoShop.getMerchantName();
        }

        ShopOrderDetailVO vo;

        // 未支付并且未过期
        if (order.unpaid()) {
            // 补充地址信息
            // 微保未支付的，不能使用默认地址填充
            if (address == null && order.getPharmacy() != CodexBase.SOURCE_WEIBAO && order.getPharmacy() != CodexBase.SOURCE_WEIBAO_AGGREGATE) {
                PersonAddress personAddress = personAddressService.getDefaultAddress(order.getPersonId());
                if (personAddress != null) {
                    address = new OrderAddress(personAddress, order.getId());
                    // 京东预算价格
                    ExpressConfig expressConfig = expressConfigService.getJDConfig();
                    if (expressConfig == null) {
                        throw new Exception("请先配置京东物流");
                    }
                    Pharmacy pharmacy = pharmacyService.getQianbs();
                    if (pharmacy == null) {
                        throw new Exception("未查询到仟佰岁药房配置。请联系系统管理员");
                    }
                    //产品类型：特惠送 PRODUCT_CODE_1 产品类型：特快送 PRODUCT_CODE_2
                    boolean isInDeliveryRange = false;
                    String[] productCodes = {JDConstant.PRODUCT_CODE_1, JDConstant.PRODUCT_CODE_2};
                    for (String productCode : productCodes) {
                        isInDeliveryRange = this.logisticsCalculations(expressConfig ,  pharmacy , address ,  order , productCode);
                        if (isInDeliveryRange) {
                            break;
                        }
                    }
                    if (!isInDeliveryRange) {
                        address = null;
                    }
                }
            }
            // 先更新订单价格，再构造对象
            vo = new ShopOrderDetailVO(order, pharmacyName);
            if(order.getPharmacy() == CodexBase.SOURCE_YF ){
                vo.setChannelType("YF");
                vo.setRefundRemark(order.getRefundRemark());
            }
            if(order.getPharmacy() == CodexBase.SOURCE_QIANBS ){
                vo.setChannelType("QBS");
            }
            if(order.getPharmacy() == CodexBase.SOURCE_YAOFANGWANG ){
                vo.setChannelType("YFW");
            }
            if (order.getPharmacy() == CodexBase.SOURCE_SHUWEIKANG) {
                vo.setChannelType("SWK");
            } else if(order.getPharmacy() == CodexBase.SOURCE_DINGDANG ){
                vo.setChannelType("DINGDANG");
                // 查询物流信息
                HuameiExpress huameiExpress = huameiExpressService.getOne(new LambdaQueryWrapper<HuameiExpress>()
                        .eq(HuameiExpress::getOrderId, orderId));
                if (huameiExpress != null) {
                    SwkExpressDetail swkExpressDetail = new SwkExpressDetail();
                    swkExpressDetail.setCourierCompany(huameiExpress.getDelivery());
                    swkExpressDetail.setTrackingNumber(huameiExpress.getDeliveryWaybillCode());
                    vo.setLogisticsInformation(swkExpressDetail);
                }
            }
            if(order.getPharmacy() == CodexBase.SOURCE_WEIBAO
                    || order.getPharmacy() == CodexBase.SOURCE_WEIBAO_AGGREGATE ){
                vo.setChannelType("WB");
            }
        } else {
            // 订单信息无需更新，直接构造对象
            vo = new ShopOrderDetailVO(order, pharmacyName);
//            如果是完成状态则编辑一下时间
            if (order.getDeliveryStatus() == 3){
                if (order.getFinishTime() != null){
                    Date updateTime = order.getFinishTime();
                    vo.setDeliveryTime(DateUtil.format(updateTime,"yyyy-MM-dd HH:mm"));
                }
            }
            if(order.getPharmacy() == CodexBase.SOURCE_YF ){
                vo.setChannelType("YF");
                vo.setRefundRemark(order.getRefundRemark());
//                如果是益丰药房 则把骑手电话显示出来
                YfExpressDetail expressDetail = yfExpressDetailService.getOne(
                        new LambdaQueryWrapper<YfExpressDetail>()
                                .eq(YfExpressDetail::getThirdPartyId, order.getTransactionNo()));
                if (expressDetail != null){

                    vo.setRiderMobile(expressDetail.getRiderPhone());
                }
            } else if(order.getPharmacy() == CodexBase.SOURCE_YAOFANGWANG ){
                vo.setChannelType("YFW");
                // 查询物流信息
                HuameiExpress huameiExpress = huameiExpressService.getByOrderId(order.getId(), HuameiExpress.SOURCE_SHOP_QIANBS);
                if (huameiExpress != null) {
                    SwkExpressDetail swkExpressDetail = new SwkExpressDetail();
                    swkExpressDetail.setCourierCompany(huameiExpress.getDelivery());
                    swkExpressDetail.setTrackingNumber(huameiExpress.getDeliveryWaybillCode());
                    vo.setLogisticsInformation(swkExpressDetail);
                }
            } if(order.getPharmacy() == CodexBase.SOURCE_DINGDANG ){
                vo.setChannelType("DINGDANG");
                // 查询物流信息
                DingDangShop dingDangShop = dingDangShopService.getByShopId(Long.valueOf(goodsList.get(0).getMerchantId()));
                HuameiExpress huameiExpress = huameiExpressService.getOne(new LambdaQueryWrapper<HuameiExpress>()
                        .eq(HuameiExpress::getOrderId, orderId));
                if (huameiExpress != null) {
                    HuameiExpressDetail huameiExpressDetail = huameiExpressDetailService.getNewestByWaybill(huameiExpress.getDeliveryWaybillCode());
                    if(dingDangShop.getShopType().equals("1")) {
                        SwkExpressDetail swkExpressDetail = new SwkExpressDetail();
                        swkExpressDetail.setCourierCompany(huameiExpressDetail.getOperationTitle());
                        swkExpressDetail.setTrackingNumber(huameiExpressDetail.getWaybillCode());
                        vo.setLogisticsInformation(swkExpressDetail);
//                        如果是叮当药房则把骑手电话和骑手配送轨迹赋值  反之则把物流公司的名称赋值
                        vo.setDeliverLocationUrl(huameiExpress.getDeliverLocationUrl());
                        vo.setRiderMobile(huameiExpress.getDelivery());
                    } else {
                        SwkExpressDetail swkExpressDetail = new SwkExpressDetail();
                        swkExpressDetail.setCourierCompany(huameiExpress.getDelivery());
                        swkExpressDetail.setTrackingNumber(huameiExpress.getDeliveryWaybillCode());
                        vo.setLogisticsInformation(swkExpressDetail);
//                        如果是物流信息  则赋值物流公司名称
                        vo.setLogisticsCompany(huameiExpress.getDelivery());
                        vo.setExpress(huameiExpressDetail);
                    }
                }
            } else {
                // 查询物流信息
                HuameiExpress huameiExpress = huameiExpressService.getByOrderId(order.getId(), HuameiExpress.SOURCE_SHOP_QIANBS);
                if (huameiExpress != null) {
                    HuameiExpressDetail huameiExpressDetail = huameiExpressDetailService.getNewestByWaybill(huameiExpress.getDeliveryWaybillCode());
                    vo.setExpress(huameiExpressDetail);
                }
            }
            if(order.getPharmacy() == CodexBase.SOURCE_QIANBS ){
                vo.setChannelType("QBS");
            }
            if(order.getPharmacy() == CodexBase.SOURCE_WEIBAO
                    || order.getPharmacy() == CodexBase.SOURCE_WEIBAO_AGGREGATE ){
                vo.setChannelType("WB");
            }
            if (order.getPharmacy() == CodexBase.SOURCE_SHUWEIKANG) {
                vo.setChannelType("SWK");
                SwkExpressDetail swkExpressDetail = swkExpressDetailService.getByShopId(String.valueOf(orderId));
                vo.setLogisticsInformation(swkExpressDetail);
            }
        }
        // 组装返回对象
        vo.setAddress(address);
        vo.setGoods(goodsList);
        List<AfterSaleRecord> afterSaleRecords = afterSaleRecordService.list(new LambdaQueryWrapper<AfterSaleRecord>()
                .eq(AfterSaleRecord::getBusinessId, orderId));
        if(afterSaleRecords.size() > 0){
            vo.setRefundRemark(afterSaleRecords.get(0).getRefundReason());
        }
        Pharmacy ph = pharmacyService.getBySource(order.getPharmacy());
        if(ph != null){
            vo.setSupportOnlineRefund(ph.getSupportOnlineRefund());
            vo.setSupportCancelBeforeDelivery(ph.getSupportCancelBeforeDelivery());
        }
        return vo;
    }

    @Override
    public ShopOrder getByOutTradeNo(String outTradeNo) {
        return this.getOne(
                new LambdaQueryWrapper<ShopOrder>()
                        .eq(ShopOrder::getOutTradeNo, outTradeNo)
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ShopOrderDetailVO changeAddress(ChangeAddressDTO dto) throws Exception {
        // 1.查询订单
        ShopOrder order = this.getById(dto.getId());
        List<OrderGoods> goodsList = this.orderGoodsService.listByOrderId(order.getId());
        PersonAddress personAddress = personAddressService.getById(dto.getAddressId());
        if(personAddress != null){
            if(StringUtils.isNotBlank(personAddress.getLng()) && StringUtils.isNotBlank(personAddress.getLat())){
                if(StringUtils.isBlank(personAddress.getDistrictCode())){
                    String code = TencentApiUtil.geocoderCode(personAddress.getLng(),personAddress.getLat());
                    personAddress.setDistrictCode(code);
                    personAddressService.updateById(personAddress);
                }
            }
        }
        OrderAddress address = new OrderAddress(personAddress, order.getId());
        ShopOrderDetailVO vo;
        String pharmacyName;
        if (order.getPharmacy() == CodexBase.SOURCE_QIANBS) {
            pharmacyName = "仟佰岁大药房";
            orderAddressService.removeByOrderId(dto.getId());

            // 京东预算价格
            ExpressConfig expressConfig = expressConfigService.getJDConfig();
            if (expressConfig == null) {
                throw new Exception("请先配置京东物流");
            }
            Pharmacy pharmacy = pharmacyService.getQianbs();
            if (pharmacy == null) {
                throw new Exception("未查询到仟佰岁药房配置。请联系系统管理员");
            }
            //产品类型：特惠送 PRODUCT_CODE_1 产品类型：特快送 PRODUCT_CODE_2
            boolean isInDeliveryRange = false;
            String[] productCodes = {JDConstant.PRODUCT_CODE_1, JDConstant.PRODUCT_CODE_2};
            for (String productCode : productCodes) {
                isInDeliveryRange = this.logisticsCalculations(expressConfig ,  pharmacy , address ,  order , productCode);
                if (isInDeliveryRange) {
                    break;
                }
            }
            if (!isInDeliveryRange) {
                throw new Exception("所选地址不在配送范围内");
            }
        } else if (order.getPharmacy() == CodexBase.SOURCE_YAOFANGWANG) {
            pharmacyName = "药房网商城";
            //药房网接口查询物流费用--未实现
            orderAddressService.removeByOrderId(dto.getId());
            HhzkCommonResponse<GetLogisticsResult> generateGetLogisticsShopJSON = hhzkMockDataGenerator.generateGetLogisticsShop(goodsList,address);
            log.info("药房网商城运费数据：{}",generateGetLogisticsShopJSON);
            if(generateGetLogisticsShopJSON.getCode() != 1){
                throw new Exception(generateGetLogisticsShopJSON.getMsg());
            }
            GetLogisticsResult getLogisticsResult = generateGetLogisticsShopJSON.getResult();
            order.setExpressAmount(new BigDecimal(getLogisticsResult.getPrice()));
            //药房网-药房ID -未实现
            order.setStoreId(String.valueOf(getLogisticsResult.getStoreid()));
            order.setLogisticsId(getLogisticsResult.getId());
            this.calcOrderDiscount(order);
            // 保存地址信息
            this.orderAddressService.save(address);
        }  else if (order.getPharmacy() == CodexBase.SOURCE_YF) {
            pharmacyName = "益丰大药房";
            orderAddressService.removeByOrderId(dto.getId());
            Pharmacy pharmacy = pharmacyService.geYf();
            if (pharmacy == null) {
                throw new Exception("未查询到益丰大药房配置。请联系系统管理员");
            }
            OrderGoods tmp = goodsList.get(0);
            List<YfShop> yfShops = yfShopService.list(new LambdaQueryWrapper<YfShop>().eq(YfShop::getMerchantId, tmp.getMerchantId()));
            YfShop yfShop = yfShops.get(0);
            boolean isInDeliveryRange = DistanceUtil.isWithin3km(Double.valueOf(address.getLng()), Double.valueOf(address.getLat()), Double.valueOf(yfShop.getLng()), Double.valueOf(yfShop.getLat()));
            if (!isInDeliveryRange) {
                throw new Exception("所选地址不在配送范围内");
            }
            /**满35包邮*/
            if (order.getGoodsAmount().compareTo(new BigDecimal("68")) >= 0) {
                order.setExpressDiscount(new BigDecimal(order.getExpressAmount().toString()));
                order.setExpressAmount(BigDecimal.ZERO);
            } else {
                order.setExpressAmount(new BigDecimal("7"));
            }
            this.calcOrderDiscount(order);
            this.orderAddressService.save(address);
        } else if (order.getPharmacy() == CodexBase.SOURCE_SHUWEIKANG) {
            pharmacyName = "数维康";
//            orderAddressService.removeByOrderId(dto.getId());
            // 保存地址信息
            this.orderAddressService.save(address);
        } else if (order.getPharmacy() == CodexBase.SOURCE_DINGDANG) {
            OrderGoods tmp = goodsList.get(0);
            CodexDingDang codexDingDang = codexDingDangMapper.selectOne(
                    new LambdaQueryWrapper<CodexDingDang>()
                            .eq(CodexDingDang::getBaseId, tmp.getBizId())
            );
            ShopLocationQueryRequest request = ShopLocationQueryRequest.builder()
                    .longitude(personAddress.getLng())
                    .latitude(personAddress.getLat())
                    .build();
            DdkyBaseResponse<ShopLocationQueryResponse> response = ddkyShopApiService.queryShopByLocation(request);
            if (response.isSuccess()) {
                ShopLocationQueryResponse data = response.getData();
                List<ShopLocationQueryResponse.ShopInfo> allShopList = new ArrayList<>();
                ShopLocationQueryResponse.ShopInfo singleShop = data.getShop();
                if (singleShop != null) {
                    allShopList.add(singleShop);
                }
                List<ShopLocationQueryResponse.ShopInfo> shopInfoList = data.getShopInfoList();
                if (shopInfoList != null && !shopInfoList.isEmpty()) {
                    allShopList.addAll(shopInfoList);
                }
                List<ShopLocationQueryResponse.ShopInfo> distinctShopList = allShopList.stream()
                        .filter(shop -> shop != null && shop.getShopId() != null)
                        .collect(Collectors.toMap(
                                ShopLocationQueryResponse.ShopInfo::getShopId,
                                shop -> shop,
                                (oldVal, newVal) -> oldVal
                        ))
                        .values()
                        .stream()
                        .collect(Collectors.toList());
                boolean cover = false;
                for (ShopLocationQueryResponse.ShopInfo shop : distinctShopList) {
                    if (shop.getShopId().toString().equals(codexDingDang.getShopId())) {
                        cover = true;
                        break;
                    }
                }
                if (!cover) {
                    throw new Exception("所选地址不在配送范围内");
                }
            }
            DingDangShop dingDangShop = dingDangShopService.getByShopId(Long.valueOf(codexDingDang.getShopId()));
            pharmacyName = dingDangShop.getName();
            // 尝试更新价格
            this.updateDingDangPrice(order, goodsList, request,codexDingDang);
            this.calcOrderDiscount(order);
            orderAddressService.removeByOrderId(dto.getId());
            this.orderAddressService.save(address);
        } else {
            throw new Exception("尚未配置该药房商城功能");
        }
        // 先更新订单价格，再构造对象
        vo = new ShopOrderDetailVO(order, pharmacyName);
        // 组装返回对象
        vo.setAddress(address);
        vo.setGoods(goodsList);

        return vo;
    }

    private void updateDingDangPrice(ShopOrder order,
                                     List<OrderGoods> goodsList,
                                     ShopLocationQueryRequest request,
                                     CodexDingDang codexDingDang) throws Exception {
        Pharmacy pharmacy = pharmacyService.getBySource(CodexBase.SOURCE_DINGDANG);
        PharmacyChannelConfig config = pharmacyChannelConfigService.getByChannel(order.getSource());
        PharmacyMenu menu = pharmacyMenuService.getByConfigAndPharmacyId(config, pharmacy.getId());

        String location = TencentApiUtil.addressProvince(request.getLongitude(), request.getLatitude());
        ShopProductDeliverQueryRequest shopProductDeliverQueryRequest = new ShopProductDeliverQueryRequest().builder()
                .shopId(Long.valueOf(codexDingDang.getShopId()))
                .city(location)
                .totalPay(Long.valueOf(order.getGoodsAmount().multiply(BigDecimal.valueOf(100)).intValue()))
                .build();
        DdkyBaseResponse<ShopProductDeliverQueryResponse> shopProductResponse =
                ddkyShopApiService.queryProductDeliver(shopProductDeliverQueryRequest);
        if(shopProductResponse.isSuccess()){
            ShopProductDeliverQueryResponse deliverQueryResponse = shopProductResponse.getData();
            order.setExpressAmount(deliverQueryResponse.getDeliverPrice());
        }
        if ((Channel.CHE_ZHU_PU_ZI.equals(order.getSource()) || Channel.CHE_ZHU_PU_ZI_O2O.equals(order.getSource()))
                && order.getGoodsAmount().compareTo(new BigDecimal("68")) >= 0) {
            order.setExpressDiscount(new BigDecimal(order.getExpressAmount().toString()));
            order.setExpressAmount(BigDecimal.ZERO);
        }
        if ((Channel.CHUN_YUN_YI_LIAO.equals(order.getSource()))) {
            BigDecimal expressAmount = order.getExpressAmount();
            BigDecimal threshold = new BigDecimal("6");
            BigDecimal discount = expressAmount.compareTo(threshold) <= 0
                    ? expressAmount
                    : threshold;
            if (expressAmount.compareTo(threshold) > 0) {
                BigDecimal discounts  = expressAmount.subtract(threshold);
                order.setExpressDiscount(discounts);
            }
            order.setExpressAmount(discount);
        }
        order.setTotalAmount(order.getGoodsAmount().add(order.getExpressAmount()));
        this.updateById(order);
        orderGoodsService.updateBatchById(goodsList);
    }

    private void calcOrderDiscount(ShopOrder order) {
        //无门诊险逻辑
        if (order.getPharmacy() != CodexBase.SOURCE_YAOFANGWANG) {
            if (pharmacyChannelConfigService.getByChannelBoolean(order.getSource())) {
                InsuranceCalcRequestDTO calcDTO = new InsuranceCalcRequestDTO(
                        order.getThirdPartyId(),
                        order.getGoodsAmount(),
                        order.getExpressAmount());
                InsuranceCalcResponseDTO calcResponse = businessSystemClient.calcInsurancePrice(calcDTO);
                order.setDiscountPrice(calcResponse);
            }
        }
        // 车主铺子，药品原价满68包邮
        if (Channel.CHE_ZHU_PU_ZI.equals(order.getSource()) || Channel.CHE_ZHU_PU_ZI_O2O.equals(order.getSource())) {
            if (order.getGoodsAmount().compareTo(new BigDecimal("68")) >= 0) {
                order.setExpressDiscount(new BigDecimal(order.getExpressAmount().toString()));
                order.setExpressAmount(BigDecimal.ZERO);
            }
        }
        this.updateById(order);
    }

    private void updateWeibaoPrice(ShopOrder order,
                                   List<OrderGoods> goodsList,
                                   WeiBaoCreateOrderRespDTO resp) {
        Pharmacy pharmacy = pharmacyService.getBySource(CodexBase.SOURCE_WEIBAO);
        PharmacyChannelConfig config = pharmacyChannelConfigService.getByChannel(order.getSource());
        PharmacyMenu menu = pharmacyMenuService.getByConfigAndPharmacyId(config, pharmacy.getId());

        // 1.更新订单价格
        BigDecimal medicalAmount = new BigDecimal(resp.getTotalProductAmount());
        medicalAmount = medicalAmount
                .multiply(new BigDecimal(menu.getDiscount()))
                .divide(new BigDecimal("100"), 2, RoundingMode.DOWN);

        order.setGoodsAmount(medicalAmount);
        order.setExpressAmount(new BigDecimal(resp.getTotalFreight()));
        if ((Channel.CHE_ZHU_PU_ZI.equals(order.getSource()) || Channel.CHE_ZHU_PU_ZI_O2O.equals(order.getSource()))
                && medicalAmount.compareTo(new BigDecimal("68")) >= 0) {
            order.setExpressDiscount(new BigDecimal(order.getExpressAmount().toString()));
            order.setExpressAmount(BigDecimal.ZERO);
        }
        if ((Channel.CHUN_YUN_YI_LIAO.equals(order.getSource()))) {
            BigDecimal expressAmount = order.getExpressAmount();
            BigDecimal threshold = new BigDecimal("6");
            BigDecimal discount = expressAmount.compareTo(threshold) <= 0
                    ? expressAmount
                    : threshold;
            if (expressAmount.compareTo(threshold) > 0) {
                BigDecimal discounts  = expressAmount.subtract(threshold);
                order.setExpressDiscount(discounts);
            }
            order.setExpressAmount(discount);
        }
        order.setTotalAmount(medicalAmount.add(order.getExpressAmount()));

        this.updateById(order);

        // 2.更新单个药品价格
        Map<String, WeiBaoCreateOrderRespDTO.Product> productMap = resp.getOrderProductInfos().stream()
                .collect(Collectors.toMap(WeiBaoCreateOrderRespDTO.Product::getProductCode, t -> t));

        for (OrderGoods item : goodsList) {
            CodexWeibao weibao = codexBaseService.getWeibaoByBaseId(Long.parseLong(item.getBizId()));
            WeiBaoCreateOrderRespDTO.Product product = productMap.get(weibao.getProductCode());
            item.setGoodsPrice(product.getPrice()
                    .multiply(new BigDecimal(menu.getDiscount()))
                    .divide(new BigDecimal("100"), 2, RoundingMode.DOWN));
            item.setTotalPrice(product.getTotalPrice()
                    .multiply(new BigDecimal(menu.getDiscount()))
                    .divide(new BigDecimal("100"), 2, RoundingMode.DOWN));
        }
        orderGoodsService.updateBatchById(goodsList);
    }

    //京东区分渠道价格计算
    private Boolean logisticsCalculations(ExpressConfig expressConfig , Pharmacy pharmacy ,OrderAddress address , ShopOrder order , String typeLogistics){
        log.info("京东物流地址查询及计算：{},订单ID：{}",typeLogistics,order);
        JSONObject json = jdClient.preCheck(expressConfig, pharmacy, address , typeLogistics);
        if (json != null && json.getIntValue("code") == 0) {
            BigDecimal expressAmount = json.getJSONObject("data").getBigDecimal("totalFreightPre");
            expressAmount = jdClient.calcExpressAmountNew(expressAmount,order.getGoodsAmount());
            if ((Channel.CHUN_YUN_YI_LIAO.equals(order.getSource()))) {
                BigDecimal threshold = new BigDecimal("6");
                BigDecimal discount = expressAmount.compareTo(threshold) <= 0
                        ? expressAmount
                        : threshold;
                if (expressAmount.compareTo(threshold) > 0) {
                    BigDecimal discounts  = expressAmount.subtract(threshold);
                    order.setExpressDiscount(discounts);
                }
                order.setExpressAmount(discount);
            } else {
                // 更新订单价格
                order.setExpressAmount(expressAmount);
            }
            order.setTypeLogistics(typeLogistics);
            this.calcOrderDiscount(order);
            // 保存地址信息
            this.orderAddressService.save(address);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public IPage<ShopOrderPageVO> page(ShopOrderQuery query) {
        IPage<ShopOrderPageVO> result = new Page<>(query.getPageNo(), query.getPageSize());
        result.setRecords(this.getBaseMapper().list(query, result));
        for (ShopOrderPageVO record : result.getRecords()) {
            if (record.getPharmacy() == CodexBase.SOURCE_WEIBAO) {
                List<WeibaoExpressDetail> weibaoExpressDetails= iWeibaoExpressDetailService.list(
                        new LambdaQueryWrapper<WeibaoExpressDetail>()
                                .eq(WeibaoExpressDetail::getDeliveryExpressNbr, record.getDeliveryWaybillCode()));
                List<LogisticsTrajectoryVO> list = weibaoExpressDetails.stream()
                        .map(detail -> {
                            LogisticsTrajectoryVO voNew = new LogisticsTrajectoryVO();
                            voNew.setOperationRemark(detail.getOperationRemark());
                            voNew.setOperationTime(detail.getOperationTime());
                            return voNew;
                        })
                        .collect(Collectors.toList());
                record.setLogisticsTrajectory(list);
            } else if(record.getPharmacy() == CodexBase.SOURCE_YF){
                List<YfExpressDetailRealTime> yfExpressDetailRealTime= iYfExpressDetailRealTimeService.list(
                        new LambdaQueryWrapper<YfExpressDetailRealTime>()
                                .eq(YfExpressDetailRealTime::getThirdPartyId, record.getThirdPartyId()));
                List<LogisticsTrajectoryVO> list = yfExpressDetailRealTime.stream()
                        .map(detail -> {
                            LogisticsTrajectoryVO voNew = new LogisticsTrajectoryVO();
                            //状态：0-未发货；1-已发货；2-已退回；3-已送达
                            if(detail.getStatus()==0){
                                voNew.setOperationRemark("未发货");
                            } else if(detail.getStatus()==1){
                                voNew.setOperationRemark("已发货");
                            } else if(detail.getStatus()==2){
                                voNew.setOperationRemark("已退回");
                            } else if(detail.getStatus()==3){
                                voNew.setOperationRemark("已送达");
                            }
                            voNew.setOperationTime(detail.getOperationTime());
                            return voNew;
                        })
                        .collect(Collectors.toList());
                record.setLogisticsTrajectory(list);
            } else {
                List<HuameiExpressDetail> huameiExpressDetails = huameiExpressDetailService.list(
                        new LambdaQueryWrapper<HuameiExpressDetail>()
                                .eq(HuameiExpressDetail::getWaybillCode, record.getDeliveryWaybillCode())
                                .eq(HuameiExpressDetail::getOrderId, record.getId()));
                List<LogisticsTrajectoryVO> list = huameiExpressDetails.stream()
                        .map(detail -> {
                            LogisticsTrajectoryVO voNew = new LogisticsTrajectoryVO();
                            voNew.setOperationRemark(detail.getOperationRemark());
                            voNew.setOperationTime(detail.getOperationTime());
                            return voNew;
                        })// 时间倒序
                        .sorted(Comparator.comparing(LogisticsTrajectoryVO::getOperationTime, Comparator.reverseOrder()))
                        .collect(Collectors.toList());
                record.setLogisticsTrajectory(list);
            }
            NuanWaReimbursement reimbursement = nuanWaReimbursementService.getByShopOrderId(record.getId());
            if (reimbursement != null) {
                record.setReimbursementAmount(reimbursement.getAmount());
            }
            List<OrderGoods> goodsList = this.orderGoodsService.listByOrderId(record.getId());
            record.setGoods(goodsList);
            if (record.overtimeUnpaid()) {
                ShopOrder order = new ShopOrder();
                order.setId(record.getId());
                order.setStatus(ShopOrder.STATUS_EXPIRE);
                this.updateById(order);

                // 恢复库存
                List<OrderGoods> list = orderGoodsService.listByOrderId(order.getId());
                for (OrderGoods goods : list) {
                    codexBaseService.recoverStock(goods.getBizId(), goods.getGoodsCount());
                }
                record.setStatus(ShopOrder.STATUS_EXPIRE);
            }

            Pharmacy ph = pharmacyService.getBySource(record.getPharmacy());
            if(ph != null){
                record.setSupportOnlineRefund(ph.getSupportOnlineRefund());
                record.setSupportCancelBeforeDelivery(ph.getSupportCancelBeforeDelivery());
            }
        }
        return result;
    }

    @Override
    public List<ShopOrderPageVO> queryList(ShopOrderQuery query) {
        return this.getBaseMapper().list(query, null);
    }

    @Override
    public void reduceStock(ShopOrder order) throws Exception {
        List<OrderGoods> goodsList = orderGoodsService.listByOrderId(order.getId());
        for (OrderGoods good : goodsList) {
            if (order.getPharmacy() == CodexBase.SOURCE_QIANBS) {
                CodexQianbs codexQianbs = codexQianbsService.getAllInfoById(good.getBizId());
                // 扣减库存
                boolean reduce = codexBaseService.reduceStock(codexQianbs.getBaseId(), new BigDecimal(good.getGoodsCount()));
                if (!reduce) {
                    throw new Exception("库存不足。请重新选择药品");
                }
            } else if (order.getPharmacy() == CodexBase.SOURCE_WEIBAO_AGGREGATE) {
                CodexWeibaoAggregate codexWeibaoAggregate = codexWeibaoAggregateService.getAllInfoById(Long.parseLong(good.getBizId()));
                // 扣减库存
                boolean reduce = codexBaseService.reduceStock(codexWeibaoAggregate.getBaseId(), new BigDecimal(good.getGoodsCount()));
                if (!reduce) {
                    throw new Exception("库存不足。请重新选择药品");
                }
            }
        }
    }

    @Override
    public void reimbursement(ShopReimbursementDTO dto) throws Exception {
        ShopOrder order = this.getById(dto.getId());
        // 根据不同渠道回调
        if (Channel.NUAN_WA.equals(order.getSource())) {
            List<OrderGoods> goodsList = orderGoodsService.listByOrderId(order.getId());
            for (OrderGoods goods : goodsList) {
                goods.setCodexBase(codexBaseService.getById(goods.getBizId()));
            }
            BizContentDTO param = new BizContentDTO(order, goodsList, dto.getReimbursementAmount());
            nuanWaClient.reimbursement(param);

            NuanWaReimbursement reimbursement = new NuanWaReimbursement();
            reimbursement.setType(NuanWaReimbursement.TYPE_SHOP);
            reimbursement.setAmount(dto.getReimbursementAmount().toString());
            reimbursement.setBizId(order.getId().longValue());
            reimbursement.setCreateTime(new Date());
            nuanWaReimbursementService.save(reimbursement);
        }
    }

    @Override
    public void shopPayNotify(PayNotifyDTO payNotify) {
        ShopOrder order = this.getByOutTradeNo(payNotify.getPayOrderNo());
        if (order.getStatus() == ShopOrder.STATUS_PAID) {
            log.info("已同步成功，退出方法");
            if (payNotify.getPayOrderId() != null) {
                order.setTransactionNo(payNotify.getPayOrderId());
                this.updateById(order);
            }
            return;
        }

        order.setStatus(ShopOrder.STATUS_PAID);
        order.setPayTime(new Date());
        order.setTransactionNo(payNotify.getPayOrderId());
        this.updateById(order);

        if (order.getPharmacy() == CodexBase.SOURCE_WEIBAO_AGGREGATE) {
            telephoneMaintenanceService.notice("WBJHTCYF");
        }

        if (order.getDeliveryType() == ShopOrder.DELIVERY_TYPE_SELF_PICKUP) {
            return;
        }

        OrderAddress orderAddress = orderAddressService.getByOrderId(order.getId());
        WeibaoOrder weibaoOrder = weibaoOrderService.getEnabledByHuameiOrderId(order.getId());
        if (weibaoOrder != null) {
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
            if (pharmacyChannelConfigService.getByChannelBoolean(order.getSource())) {
                businessSystemClient.useReimbursement(order.getDiscountId());
            }
        }).start();
    }

    @Override
    public void shopYfPayNotify(String outTradeNo) {
        ShopOrder order = this.getOne(
                new LambdaQueryWrapper<ShopOrder>()
                        .eq(ShopOrder::getOutTradeNo, outTradeNo)
        );
        order.setStatus(ShopOrder.STATUS_PAID);
        order.setPayTime(new Date());
        order.setTransactionNo(outTradeNo);
        this.updateById(order);
        telephoneMaintenanceService.notice("YFJHTCYF");
        if (order.getDeliveryType() == ShopOrder.DELIVERY_TYPE_SELF_PICKUP) {
            return;
        }
        OrderAddress orderAddress = orderAddressService.getByOrderId(order.getId());
        this.updateById(order);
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
            if (Channel.CHE_ZHU_PU_ZI.equals(order.getSource())) {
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
        }).start();
    }


    public void shopYaoFangPayNotify(String outTradeNo) {
        ShopOrder order = this.getOne(
                new LambdaQueryWrapper<ShopOrder>()
                        .eq(ShopOrder::getOutTradeNo, outTradeNo)
        );
        order.setStatus(ShopOrder.STATUS_PAID);
        order.setPayTime(new Date());
        order.setTransactionNo(outTradeNo);
        this.updateById(order);
        telephoneMaintenanceService.notice("YFJHTCYF");
        if (order.getDeliveryType() == ShopOrder.DELIVERY_TYPE_SELF_PICKUP) {
            return;
        }
        OrderAddress orderAddress = orderAddressService.getByOrderId(order.getId());
        this.updateById(order);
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
            if (Channel.CHE_ZHU_PU_ZI.equals(order.getSource())) {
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
        }).start();
    }

    @Override
    public void shopDingDangPayNotify(String outTradeNo) {
        ShopOrder order = this.getOne(
                new LambdaQueryWrapper<ShopOrder>()
                        .eq(ShopOrder::getId, outTradeNo)
        );
        order.setStatus(ShopOrder.STATUS_PAID);
        order.setPayTime(new Date());
        order.setTransactionNo(outTradeNo);
        this.updateById(order);
        telephoneMaintenanceService.notice("YFJHTCYF");
        if (order.getDeliveryType() == ShopOrder.DELIVERY_TYPE_SELF_PICKUP) {
            return;
        }
        OrderAddress orderAddress = orderAddressService.getByOrderId(order.getId());
        this.updateById(order);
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
            if (Channel.CHE_ZHU_PU_ZI.equals(order.getSource())) {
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
        }).start();
    }


    @Override
    public IPage<SwkDataDTO> listShopBySwkData(SwkDataQuery query) {
        IPage<SwkDataDTO> result = new Page<>(query.getPageNo(), query.getPageSize());
        List<SwkDataDTO> swkDataDTOS = this.baseMapper.listShopBySwkData(query, result);
        for (SwkDataDTO dto : swkDataDTOS) {
            if (dto.getFpStatue() == null){
                dto.setFpStatue(2);
            }
        }
        result.setRecords(swkDataDTOS);
        return result;
    }

    @Override
    public IPage<SwkDataDTO> listShopBySwkPDFData(SwkDataQuery query) {
        IPage<SwkDataDTO> result = new Page<>(query.getPageNo(), query.getPageSize());
        List<SwkDataDTO> swkDataDTOS = this.baseMapper.listShopBySwkPDFData(query, result);
        result.setRecords(swkDataDTOS);
        return result;
    }

    @Override
    public List<SwkDataDTO> listShopBySwkDataExportXls(SwkDataQuery query) {
        return this.baseMapper.listShopBySwkPDFDataExportXls(query);
    }

    @Override
    public List<HuameiExpressDetailVO> getOrderExpressDetail(Long orderId) {
        ShopOrder shopOrder = this.getById(orderId);
        if (shopOrder.getPharmacy() == CodexBase.SOURCE_DINGDANG) {
            List<HuameiExpressDetail> list = huameiExpressDetailService.getByWaybill(String.valueOf(orderId));
            return list.stream().map(HuameiExpressDetailVO::new).collect(Collectors.toList());
        }
        return null;
    }
}
