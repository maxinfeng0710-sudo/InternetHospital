package com.zeroy.huamei.shop.service.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.common.TencentApiUtil;
import com.zeroy.huamei.hospital.address.entity.PersonAddress;
import com.zeroy.huamei.hospital.address.service.IPersonAddressService;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.codex.entity.CodexQianbs;
import com.zeroy.huamei.hospital.codex.entity.CodexWeibaoAggregate;
import com.zeroy.huamei.hospital.codex.entity.CodexWeibaoTemp;
import com.zeroy.huamei.hospital.codex.entity.*;
import com.zeroy.huamei.hospital.codex.mapper.CodexDingDangMapper;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import com.zeroy.huamei.hospital.codex.service.*;
import com.zeroy.huamei.hospital.pharmacy.entity.Pharmacy;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyChannelConfig;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyMenu;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyChannelConfigService;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyDeliveryConfigService;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyMenuService;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyService;
import com.zeroy.huamei.hospital.pharmacy.vo.PharmacyDeliveryConfigVO;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.req.ShopLocationQueryRequest;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.req.ShopProductListQueryRequest;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.DdkyBaseResponse;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.ShopBaseProductListQueryResponse;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.ShopByidResponse;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.ShopLocationQueryResponse;
import com.zeroy.huamei.hospital.rpc.dingdang.service.DdkyShopApiService;
import com.zeroy.huamei.hospital.rpc.webao.WeiBaoClient;
import com.zeroy.huamei.hospital.rpc.webao.dto.resp.WeiBaoShopRespDTO;
import com.zeroy.huamei.hospital.thirdParty.dingdang.entity.DingDangShop;
import com.zeroy.huamei.hospital.thirdParty.dingdang.service.DingDangShopService;
import com.zeroy.huamei.hospital.thirdParty.shopAudit.entity.ShopAudit;
import com.zeroy.huamei.hospital.thirdParty.shopAudit.service.ShopAuditService;
import com.zeroy.huamei.hospital.zeroyDrugControl.entity.ZeroyDrugControl;
import com.zeroy.huamei.hospital.zeroyDrugControl.service.IZeroyDrugControlService;
import com.zeroy.huamei.shop.entity.OrderGoods;
import com.zeroy.huamei.hospital.thirdParty.yifeng.service.YfShopService;
import com.zeroy.huamei.hospital.thirdParty.yifeng.entity.YfShop;
import com.zeroy.huamei.hospital.thirdParty.yifeng.util.DistanceUtil;
import com.zeroy.huamei.shop.entity.ShopOrder;
import com.zeroy.huamei.shop.entity.WeibaoKeyword;
import com.zeroy.huamei.shop.service.IOrderGoodsService;
import com.zeroy.huamei.shop.service.IShopOrderService;
import com.zeroy.huamei.shop.service.IShopService;
import com.zeroy.huamei.shop.service.IWeibaoKeywordService;
import com.zeroy.huamei.shop.vo.ShopPharmacyVO;
import com.zeroy.huamei.shop.vo.ShopVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@DS("hmService")
@Slf4j
public class ShopServiceImpl implements IShopService {

    private final ICodexBaseService codexBaseService;
    private final ICodexQianbsService codexQianbsService;
    private final ICodexYaoFangWangService codexYaoFangWangService;
    private final IPersonAddressService personAddressService;
    private final IPharmacyChannelConfigService pharmacyChannelConfigService;
    private final IPharmacyMenuService pharmacyMenuService;
    private final IPharmacyService pharmacyService;
    private final IShopOrderService shopOrderService;
    private final IWeibaoKeywordService weibaoKeywordService;
    private final WeiBaoClient weiBaoClient;
    private final IPharmacyDeliveryConfigService pharmacyDeliveryConfigService;
    private final ICodexWeibaoAggregateService codexWeibaoAggregateService;
    private final IOrderGoodsService orderGoodsService;
    private final ICodexWeibaoService codexWeibaoService;
    private final ICodexWeibaoTempService codexWeibaoTempService;
    private final ICodexShuWeiKangService codexShuWeiKangService;

    private final YfShopService yfShopService;
    private final ICodexYfService codexYfService;

    private final IZeroyDrugControlService zeroyDrugControlService;

    private final ShopAuditService shopAuditService;

    private final DdkyShopApiService ddkyShopApiService;
    private final DingDangShopService dingDangShopService;
    private final CodexDingDangMapper codexDingDangMapper;

    @Value("${wb.id}")
    private String WEI_BAO_ID;

    @Value("${wb.juheid}")
    private String WEI_BAO_JUHE_ID;

    @Value("${ddky.open.shop-id}")
    private String DING_DANG_SHOP_ID;

    @Override
    public List<ShopPharmacyVO> listShops(String lng, String lat, String channelId) throws Exception {
        log.info("channelID:{}",channelId);
        List<ShopPharmacyVO> shops = new ArrayList<>();

        Pharmacy pharmacyWeibao = pharmacyService.getBySource(CodexBase.SOURCE_DINGDANG);
        PharmacyDeliveryConfigVO weibaoDeliveryConfig = pharmacyDeliveryConfigService.getByPharmacyId(pharmacyWeibao.getId());
        // 判断需不需要展示微保
        PharmacyChannelConfig config = pharmacyChannelConfigService.getByChannel(channelId);

//        如果是数维康则只展示数维康
        Pharmacy pharmacyShuWeiKang = pharmacyService.getBySource(CodexBase.SOURCE_SHUWEIKANG);
        if(pharmacyShuWeiKang != null && "163".equals(channelId)) {
            List<ShopAudit> shopAudits = shopAuditService.list(new LambdaQueryWrapper<ShopAudit>()
                    .eq(ShopAudit::getPharmacyId, pharmacyShuWeiKang.getId()));
            if(shopAudits.size() > 0) {
                ShopAudit shopAudit = shopAudits.get(0);
                if(shopAudit.getAuditStatus() != 2){
                    pharmacyShuWeiKang.setQualification(shopAudit.getQualification());
                    shops.add(new ShopPharmacyVO(pharmacyShuWeiKang, 2));
                }
            } else {
                shops.add(new ShopPharmacyVO(pharmacyShuWeiKang, 2));
            }
//            直接返回
            return shops;
        }

        if(config != null){
            if(config.getAllowOto()){
                if (StrUtil.isNotBlank(config.getMenuIds())) {
                    String[] menuIds = config.getMenuIds().split(",");
                    // 返回益丰药房
                    List<YfShop> filteredShops = yfShopService.findPointsWithinDistance(lng,lat);
                    log.info("益丰患者端查药房：{}", JSON.toJSONString(filteredShops));
                    for (String menuId : menuIds) {
                        PharmacyMenu menu = pharmacyMenuService.getById(menuId);
                        if(filteredShops.size() > 0) {
                            YfShop yfShop = filteredShops.get(0);
                            if (yfShop != null) {
                                if (Objects.equals(menu.getPharmacyId(), yfShop.getPharmacyId())) {
                                    List<ShopPharmacyVO> shopPharmacyVOS = filteredShops.stream()
                                            .map(ShopPharmacyVO::new)
                                            .collect(Collectors.toList());
                                    shops.addAll(shopPharmacyVOS);
                                    break;
                                }
                            }
                        }
                    }
                }
            }
        }



        if(config != null){
            if(config.getAllowOto()){
                if (StrUtil.isNotBlank(config.getMenuIds())) {
                    String[] menuIds = config.getMenuIds().split(",");
                    for (String menuId : menuIds) {
                        PharmacyMenu menu = pharmacyMenuService.getById(menuId);
                            // 返回药房网药房
                        Pharmacy pharmacyyaofangwang = pharmacyService.getBySource(CodexBase.SOURCE_YAOFANGWANG);
                        if (pharmacyyaofangwang != null) {
                            if (Objects.equals(menu.getPharmacyId(), pharmacyyaofangwang.getId())) {
                               List<ShopAudit> shopAudits = shopAuditService.list(new LambdaQueryWrapper<ShopAudit>()
                                       .eq(ShopAudit::getPharmacyId, pharmacyyaofangwang.getId()));
                               if(shopAudits.size() > 0) {
                                   ShopAudit shopAudit = shopAudits.get(0);
                                   if(shopAudit.getAuditStatus() != 2){
                                       pharmacyyaofangwang.setQualification(shopAudit.getQualification());
                                       shops.add(new ShopPharmacyVO(pharmacyyaofangwang, 2));
                                   }
                               } else {
                                   shops.add(new ShopPharmacyVO(pharmacyyaofangwang, 2));
                               }
                               break;
                            }
                        }
                    }
                }
            }
        }

        // 快递药房是否展示
        boolean showWeibaoB2C = false;
        // 同城药房是否展示
        boolean showWeibaoO2O = false;

        if (StrUtil.isEmpty(lng) || StrUtil.isEmpty(lat)) {
            // 返回仟佰岁药房
            Pharmacy pharmacyQianbs = pharmacyService.getBySource(CodexBase.SOURCE_QIANBS);
            if(pharmacyQianbs != null) {
                List<ShopAudit> shopAudits = shopAuditService.list(new LambdaQueryWrapper<ShopAudit>()
                        .eq(ShopAudit::getPharmacyId, pharmacyQianbs.getId()));
                if(shopAudits.size() > 0) {
                    ShopAudit shopAudit = shopAudits.get(0);
                    if(shopAudit.getAuditStatus() != 2){
                        pharmacyQianbs.setQualification(shopAudit.getQualification());
                        shops.add(new ShopPharmacyVO(pharmacyQianbs, 2));
                    }
                } else {
                    shops.add(new ShopPharmacyVO(pharmacyQianbs, 2));
                }
            }
            return shops;
        }

        String location = TencentApiUtil.address(lng, lat);
        if (weibaoDeliveryConfig.canBeDelivered(location)) {
            if (config == null) {
                showWeibaoB2C = true;
                showWeibaoO2O = true;
            } else {
                // 是否允许同城没有配置，不显示同城店铺
                if (config.getAllowOto() != null && config.getAllowOto()) {
                    showWeibaoO2O = true;
                }
                // 折扣目录没有配置，不显示快递店铺
                if (StrUtil.isNotBlank(config.getMenuIds())) {
                    String[] menuIds = config.getMenuIds().split(",");
                    for (String menuId : menuIds) {
                        PharmacyMenu menu = pharmacyMenuService.getById(menuId);
                        if (Objects.equals(menu.getPharmacyId(), pharmacyWeibao.getId())) {
                            showWeibaoB2C = true;
                            break;
                        }
                    }
                } else {
                    showWeibaoB2C = true;
                }
            }
        }

        // 返回叮当药房
        if (showWeibaoB2C || showWeibaoO2O) {
            try {
                if (StrUtil.isNotBlank(config.getMenuIds())) {
                    String[] menuIds = config.getMenuIds().split(",");
                    for (String menuId : menuIds) {
                        List<PharmacyMenu> pharmacyMenus = pharmacyMenuService.list(new LambdaQueryWrapper<PharmacyMenu>()
                                .eq(PharmacyMenu::getPharmacyId, DING_DANG_SHOP_ID)
                                .eq(PharmacyMenu::getId, menuId)
                        );
                        if(pharmacyMenus.size() > 0) {
                            ShopLocationQueryRequest request = ShopLocationQueryRequest.builder()
                                    .longitude(lng)
                                    .latitude(lat)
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

                                for(ShopLocationQueryResponse.ShopInfo shopInfo : distinctShopList){
                                    DdkyBaseResponse<ShopByidResponse> shop =ddkyShopApiService.queryShopByLocationbyid(shopInfo.getShopId());
                                    if (response.isSuccess()) {
                                        ShopByidResponse shopData = shop.getData();
                                        ShopByidResponse.CertificationDTO certification = shopData.getCertification();
                                        if(certification != null) {
                                            List<String> zizhiImgUrls = certification.getZizhiImgUrls();
                                            if(zizhiImgUrls.size() > 0) {
                                                shopInfo.setZizhiImgUrls(zizhiImgUrls);
                                            }
                                        }

                                    }
                                }
                                List<DingDangShop> dingDangShops = distinctShopList.stream().map(DingDangShop::new).collect(Collectors.toList());
                                dingDangShopService.saveShop(dingDangShops);
                                shops.addAll(
                                        distinctShopList.stream()
                                                .map(shopInfo -> new ShopPharmacyVO(shopInfo, Long.valueOf(DING_DANG_SHOP_ID)))
                                                .collect(Collectors.toList())

                                );
                                // 移除指定两个商户id的数据
                                shops.removeIf(shop ->
                                        shop.getMerchantId().equals(205878L) ||
                                                shop.getMerchantId().equals(212298L)
                                );
                            }
                            break;
                        }
                    }
                }
            }catch (Exception e){
                log.error("叮当药房查询药房失败-请联系管理员");
            }
        }

        // 返回仟佰岁药房
        Pharmacy pharmacyQianbs = pharmacyService.getBySource(CodexBase.SOURCE_QIANBS);
        if(pharmacyQianbs != null) {
            List<ShopAudit> shopAudits = shopAuditService.list(new LambdaQueryWrapper<ShopAudit>()
                    .eq(ShopAudit::getPharmacyId, pharmacyQianbs.getId()));
            if(shopAudits.size() > 0) {
                ShopAudit shopAudit = shopAudits.get(0);
                if(shopAudit.getAuditStatus() != 2){
                    pharmacyQianbs.setQualification(shopAudit.getQualification());
                    shops.add(new ShopPharmacyVO(pharmacyQianbs, 2));
                }
            } else {
                shops.add(new ShopPharmacyVO(pharmacyQianbs, 2));
            }
        }
        return shops;
    }

    @Override
    public List<String> listTypes(String channelId, Long shopId, Long merchantId) {
        List<String> types;
        if (merchantId == null) {
            Pharmacy pharmacy = pharmacyService.getById(shopId);
            PharmacyChannelConfig config = pharmacyChannelConfigService.getByChannel(channelId);
            PharmacyMenu menu = pharmacyMenuService.getByConfigAndPharmacyId(config, shopId);
            types = codexBaseService.listTypesByMenu(menu, pharmacy.getSource());
        } else {
            Pharmacy pharmacy = pharmacyService.getById(shopId);
            if (pharmacy!= null && pharmacy.getSource() == CodexBase.SOURCE_YF) {
                PharmacyChannelConfig config = pharmacyChannelConfigService.getByChannel(channelId);
                PharmacyMenu menu = pharmacyMenuService.getByConfigAndPharmacyId(config, shopId);
                types = codexBaseService.listTypesByYfMenu(menu, pharmacy.getSource());
            } else if (pharmacy!= null && pharmacy.getSource() == CodexBase.SOURCE_DINGDANG) {
                types = weibaoKeywordService.list().stream().map(WeibaoKeyword::getWord).collect(Collectors.toList());
            } else {
                // 微保
                types = weibaoKeywordService.list().stream().map(WeibaoKeyword::getWord).collect(Collectors.toList());
            }
        }
        return types;
    }

    @Override
    public IPage<ShopVO> listByType(String channelId,
                                    String type,
                                    Long shopId,
                                    Long merchantId,
                                    Integer pageNo,
                                    Integer pageSize) throws Exception {
        codexBaseService.controlCategoryShop(type);
        IPage<ShopVO> result = new Page<>();
        List<ShopVO> records = new ArrayList<>();
        PharmacyChannelConfig config = pharmacyChannelConfigService.getByChannel(channelId);
        PharmacyMenu menu = null;
        if (merchantId == null) {
            menu = pharmacyMenuService.getByConfigAndPharmacyId(config, shopId);
            CodexQuery codexQuery = new CodexQuery();
            codexQuery.setPageNo(pageNo);
            codexQuery.setPageSize(pageSize);
            codexQuery.setType(type);
            codexQuery.setMinStock(1);
            codexQuery.setMenuId(menu.getId());
            Pharmacy pharmacy = pharmacyService.getById(shopId);
            if (pharmacy.getSource() == CodexBase.SOURCE_QIANBS) {
                IPage<CodexQianbs> pageList = codexQianbsService.queryPageList(codexQuery);
                result = new Page<>(pageList.getCurrent(), pageList.getSize(), pageList.getTotal(), pageList.isSearchCount());
                records = pageList.getRecords().stream().map(ShopVO::new).collect(Collectors.toList());
            } else if (pharmacy.getSource() == CodexBase.SOURCE_YAOFANGWANG) {
                codexQuery.setGoodsState(1);
                IPage<CodexYaoFangWang> pageList = codexYaoFangWangService.queryPageList(codexQuery);
                result = new Page<>(pageList.getCurrent(), pageList.getSize(), pageList.getTotal(), pageList.isSearchCount());
                records = pageList.getRecords().stream().map(ShopVO::new).collect(Collectors.toList());
            } else if (pharmacy.getSource() == CodexBase.SOURCE_WEIBAO_AGGREGATE) {
                IPage<CodexWeibaoAggregate> pageList = codexWeibaoAggregateService.queryPageList(codexQuery);
                result = new Page<>(pageList.getCurrent(), pageList.getSize(), pageList.getTotal(), pageList.isSearchCount());
                records = pageList.getRecords().stream().map(ShopVO::new).collect(Collectors.toList());
            } else if (pharmacy.getSource() == CodexBase.SOURCE_SHUWEIKANG){
                IPage<CodexShuWeiKang> pageList = codexShuWeiKangService.queryPageList(codexQuery);
                result = new Page<>(pageList.getCurrent(), pageList.getSize(), pageList.getTotal(), pageList.isSearchCount());
                records = pageList.getRecords().stream().map(ShopVO::new).collect(Collectors.toList());
            }
        } else {
            Pharmacy pharmacy = pharmacyService.getById(shopId);
            if (pharmacy != null && pharmacy.getSource() == CodexBase.SOURCE_YF) {
                menu = pharmacyMenuService.getByConfigAndPharmacyId(config, shopId);
                CodexQuery codexQuery = new CodexQuery();
                codexQuery.setPageNo(pageNo);
                codexQuery.setPageSize(pageSize);
                codexQuery.setType(type);
                codexQuery.setGoodsState(1);
                codexQuery.setMerchantId(merchantId);
                IPage<CodexYf> pageList = codexYfService.queryPageList(codexQuery);
                result = new Page<>(pageList.getCurrent(), pageList.getSize(), pageList.getTotal(), pageList.isSearchCount());
                records = pageList.getRecords().stream().map(ShopVO::new).collect(Collectors.toList());
            } else if (pharmacy != null && pharmacy.getSource() == CodexBase.SOURCE_DINGDANG) {
                Pharmacy dingdang = pharmacyService.getDingDang();
                menu = pharmacyMenuService.getByConfigAndPharmacyId(config, dingdang.getId());
                ShopProductListQueryRequest request = ShopProductListQueryRequest.builder()
                        .shopId(Long.valueOf(merchantId))
                        .pageNo(pageNo)
                        .name(type)
                        .pageSize(pageSize)
                        .build();
                DdkyBaseResponse<ShopBaseProductListQueryResponse> response = ddkyShopApiService.queryShopByProductList(request,menu.getId());
                // 3. 取出响应数据
                ShopBaseProductListQueryResponse data = response.getData();
                if (response.isSuccess() && data != null && CollectionUtils.isNotEmpty(data.getRows())) {
                    List<ShopBaseProductListQueryResponse.ProductInfo> rows = data.getRows();
                    records = rows.stream().map(ShopVO::new).collect(Collectors.toList());
                    result = new Page<>(data.getPageNo(), data.getPageSize(), data.getTotal(), true);
                } else {
                    records = new ArrayList<>();
                    result = new Page<>(pageNo, pageSize, 0, true);
                }
            }
        }
        for (ShopVO record : records) {
            record.setShopId(shopId);
            record.setMerchantId(merchantId);
            if (config != null && config.getShowOriginalPrice()) {
                record.setOriginalPrice(record.getPrice());
                if (menu == null) {
                    record.setPrice(record.getPrice());
                } else {
                    record.setPrice(record.getPrice().multiply(new BigDecimal(menu.getDiscount())).divide(new BigDecimal("100"), 2, RoundingMode.DOWN));
                }
            } else {
                if (menu == null) {
                    record.setPrice(record.getPrice());
                } else {
                    record.setPrice(record.getPrice().multiply(new BigDecimal(menu.getDiscount())).divide(new BigDecimal("100"), 2, RoundingMode.DOWN));
                }
            }
        }
        // 管制药品过滤处理
        List<ZeroyDrugControl> zeroyDrugControls = zeroyDrugControlService.list();
        if (zeroyDrugControls != null && !zeroyDrugControls.isEmpty()) {
            records = records.stream()
                    .filter(record -> {
                        String generalName = record.getGeneralName(); // 获取药品通用名
                        // 如果药品没有通用名，则保留该药品
                        if (generalName == null || generalName.trim().isEmpty()) {
                            return true;
                        }
                        // 检查是否包含任何管制药品名称
                        for (ZeroyDrugControl control : zeroyDrugControls) {
                            String productName = control.getProductName(); // 管制药品通用名

                            // 如果管制药品名称为空，则跳过比较
                            if (productName == null || productName.trim().isEmpty()) {
                                continue;
                            }

                            // 模糊匹配检查：如果通用名包含管制药品名称则排除
                            if (generalName.toLowerCase().contains(productName.toLowerCase())) {
                                log.info("发现管制药品: {} 被过滤掉", generalName);
                                return false; // 过滤掉该药品
                            }
                        }
                        return true; // 保留该药品
                    })
                    .collect(Collectors.toList());
        }
        result.setRecords(records);
        return result;
    }

    @Override
    public List<PersonAddress>  getMyAddressByOrderId(Integer orderId, String wechatId) throws Exception {
        List<PersonAddress> addresses = personAddressService.listByWeChatId(wechatId);
        ShopOrder order = shopOrderService.getById(orderId);
        Pharmacy pharmacy = pharmacyService.getBySource(order.getPharmacy());
        PharmacyDeliveryConfigVO vo = pharmacyDeliveryConfigService.getByPharmacyId(pharmacy.getId());
        if (pharmacy.getSource() == CodexBase.SOURCE_WEIBAO) {
            // 取一条药品，获取它的商店相关信信息
            List<OrderGoods> goodsList = orderGoodsService.listByOrderId(orderId);
            OrderGoods tmp = goodsList.get(0);
            CodexBase codexBase = codexBaseService.getById(tmp.getBizId());
            CodexWeibao codexWeibao = codexWeibaoService.getByBaseId(codexBase.getId());
            CodexWeibaoTemp weibaoTemp = codexWeibaoTempService.getByProductCode(codexWeibao.getProductCode());

            for (PersonAddress personAddress : addresses) {
                boolean cover = vo.canBeDelivered(personAddress.fullAddress());
                List<WeiBaoShopRespDTO> shops = weiBaoClient.shop(personAddress.getLng(), personAddress.getLat());
                if (cover) {
                    cover = false;
                    for (WeiBaoShopRespDTO shop : shops) {
                        if (shop.getShopId().equals(weibaoTemp.getShopId())
                                && shop.getMerchantId().equals(weibaoTemp.getMerchantId())) {
                            cover = true;
                            break;
                        }
                    }
                }
                personAddress.setCover(cover);
            }
        } else if (pharmacy.getSource() == CodexBase.SOURCE_YF) {
            List<OrderGoods> goodsList = orderGoodsService.listByOrderId(orderId);
            OrderGoods tmp = goodsList.get(0);
            List<YfShop> yfShops = yfShopService.list(new LambdaQueryWrapper<YfShop>().eq(YfShop::getMerchantId, tmp.getMerchantId()));
            YfShop yfShop = yfShops.get(0);
            for (PersonAddress personAddress : addresses) {
                boolean cover = vo.canBeDelivered(personAddress.fullAddress());
                if (cover) {
                    boolean isInDeliveryRange = DistanceUtil.isWithin3km(Double.valueOf(personAddress.getLng()), Double.valueOf(personAddress.getLat()), Double.valueOf(yfShop.getLng()), Double.valueOf(yfShop.getLat()));
                    cover = isInDeliveryRange;
                }
                personAddress.setCover(cover);
            }
        }  else if (pharmacy.getSource() == CodexBase.SOURCE_DINGDANG) {
            List<OrderGoods> goodsList = orderGoodsService.listByOrderId(orderId);
            OrderGoods tmp = goodsList.get(0);
            CodexDingDang codexDingDang = codexDingDangMapper.selectOne(
                    new LambdaQueryWrapper<CodexDingDang>()
                            .eq(CodexDingDang::getBaseId, tmp.getBizId())
            );
            for (PersonAddress personAddress : addresses) {
                if (personAddress.isHkOrMacaoOrTaiWan()) {
                    personAddress.setCover(false);
                    continue;
                }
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
                    personAddress.setCover(false);
                    for (ShopLocationQueryResponse.ShopInfo shop : distinctShopList) {
                        if (shop.getShopId().toString().equals(codexDingDang.getShopId())) {
                            personAddress.setCover(true);
                            break;
                        }
                    }
                }
            }
        } else {
            for (PersonAddress personAddress : addresses) {
                personAddress.setCover(vo.canBeDelivered(personAddress.fullAddress()));
            }
        }
        return addresses;
    }

    @Override
    public List<PersonAddress> getMyAddressByShopId(Long shopId, Long merchantId, String wechatId) throws Exception {
        Pharmacy pharmacy;
        if (merchantId == null) {
            pharmacy = pharmacyService.getById(shopId);
        } else {
            pharmacy = pharmacyService.getById(shopId);
            if(pharmacy == null){
                pharmacy = pharmacyService.getWeibao();
            }
        }
        PharmacyDeliveryConfigVO vo = pharmacyDeliveryConfigService.getByPharmacyId(pharmacy.getId());
        List<PersonAddress> addresses = personAddressService.listByWeChatId(wechatId);

        if (pharmacy.getSource() == CodexBase.SOURCE_YF) {
            List<YfShop> yfShops = yfShopService.list(new LambdaQueryWrapper<YfShop>().eq(YfShop::getMerchantId, merchantId));
            YfShop yfShop = yfShops.get(0);
            for (PersonAddress personAddress : addresses) {
                boolean cover = vo.canBeDelivered(personAddress.fullAddress());
                if (cover) {
                    boolean isInDeliveryRange = DistanceUtil.isWithin3km(Double.valueOf(personAddress.getLng()), Double.valueOf(personAddress.getLat()), Double.valueOf(yfShop.getLng()), Double.valueOf(yfShop.getLat()));
                    cover = isInDeliveryRange;
                }
                personAddress.setCover(cover);
            }
        } else if (pharmacy.getSource() == CodexBase.SOURCE_DINGDANG) {
            for (PersonAddress personAddress : addresses) {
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
                    personAddress.setCover(false);
                    for (ShopLocationQueryResponse.ShopInfo shop : distinctShopList) {
                        if (shop.getShopId().equals(merchantId)) {
                            personAddress.setCover(true);
                            break;
                        }
                    }
                }
            }
        } else {
            for (PersonAddress personAddress : addresses) {
                boolean cover = vo.canBeDelivered(personAddress.fullAddress());
                // 如果配置可覆盖，再查询微保药房是否可覆盖
                if (cover && merchantId != null) {
                    List<WeiBaoShopRespDTO> shops = weiBaoClient.shop(personAddress.getLng(), personAddress.getLat());
                    cover = false;
                    for (WeiBaoShopRespDTO shop : shops) {
                        if (shop.getShopId().equals(shopId)
                                && shop.getMerchantId().equals(merchantId)) {
                            cover = true;
                            break;
                        }
                    }
                }
                personAddress.setCover(cover);
            }
        }
        return addresses;
    }


}
