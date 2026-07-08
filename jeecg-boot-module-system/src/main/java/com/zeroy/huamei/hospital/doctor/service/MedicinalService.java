package com.zeroy.huamei.hospital.doctor.service;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.common.TencentApiUtil;
import com.zeroy.huamei.hospital.address.entity.PersonAddress;
import com.zeroy.huamei.hospital.address.entity.PersonAddressTmp;
import com.zeroy.huamei.hospital.address.service.IPersonAddressService;
import com.zeroy.huamei.hospital.address.service.IPersonAddressTmpService;
import com.zeroy.huamei.hospital.api.yifeng.dto.PharmacyDataDTO;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.doctor.mapper.MedicinalMapper;
import com.zeroy.huamei.hospital.doctor.vo.MedicinalVO;
import com.zeroy.huamei.hospital.doctor.vo.QueryAddressWhenPrescribeVO;
import com.zeroy.huamei.hospital.doctor.vo.ShopVO;
import com.zeroy.huamei.hospital.pharmacy.entity.*;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyChannelConfigService;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyDeliveryConfigService;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyMenuService;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyService;
import com.zeroy.huamei.hospital.pharmacy.vo.PharmacyDeliveryConfigVO;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationService;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.req.ShopLocationQueryRequest;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.req.ShopProductListQueryRequest;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.DdkyBaseResponse;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.ShopLocationQueryResponse;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.ShopProductListQueryResponse;
import com.zeroy.huamei.hospital.rpc.dingdang.service.DdkyShopApiService;
import com.zeroy.huamei.hospital.rpc.webao.WeiBaoClient;
import com.zeroy.huamei.hospital.rpc.webao.dto.resp.WeiBaoShopRespDTO;
import com.zeroy.huamei.hospital.rpc.yifeng.YfClient;
import com.zeroy.huamei.hospital.thirdParty.dingdang.entity.DingDangShop;
import com.zeroy.huamei.hospital.thirdParty.dingdang.service.DingDangShopService;
import com.zeroy.huamei.hospital.thirdParty.shopAudit.entity.ShopAudit;
import com.zeroy.huamei.hospital.thirdParty.shopAudit.service.ShopAuditService;
import com.zeroy.huamei.hospital.thirdParty.yifeng.service.YfShopService;
import com.zeroy.huamei.hospital.thirdParty.yifeng.entity.YfShop;
import com.zeroy.huamei.hospital.zeroyDrugControl.entity.ZeroyDrugControl;
import com.zeroy.huamei.hospital.zeroyDrugControl.service.IZeroyDrugControlService;
import jodd.util.StringUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import javax.validation.ValidationException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lty
 */
@Service
@RequiredArgsConstructor
@DS("hmService")
@Slf4j
public class MedicinalService {

    private final MedicinalMapper mapper;
    private final IPharmacyChannelConfigService pharmacyChannelConfigService;
    private final IQuoteInterrogationService quoteInterrogationService;
    private final IPharmacyMenuService pharmacyMenuService;
    private final IPharmacyService pharmacyService;
    private final WeiBaoClient weiBaoClient;
    private final IPersonAddressService personAddressService;
    private final IPersonAddressTmpService personAddressTmpService;
    private final IPharmacyDeliveryConfigService pharmacyDeliveryConfigService;
    private final YfShopService yfShopService;
    private final YfClient yfClient;
    private final IZeroyDrugControlService zeroyDrugControlService;
    private final ShopAuditService shopAuditService;
    private final DdkyShopApiService ddkyShopApiService;
    private final DingDangShopService dingDangShopService;


    public QueryAddressWhenPrescribeVO queryAddressWhenPrescribe(String id) throws Exception {
        QueryAddressWhenPrescribeVO queryAddressWhenPrescribeVO = new QueryAddressWhenPrescribeVO();
        QuoteInterrogation quoteInterrogation = quoteInterrogationService.getById(id);
        if (StringUtil.isNotBlank(quoteInterrogation.getConfirmAddress())) {
            queryAddressWhenPrescribeVO.setStatue(1);
            PersonAddress personAddress = personAddressService.getById(quoteInterrogation.getAddressId());
            queryAddressWhenPrescribeVO.setPersonAddressOld(personAddress);
        } else {
            queryAddressWhenPrescribeVO.setStatue(0);
        }
        PersonAddress personAddress = personAddressService.getById(quoteInterrogation.getAddressDoctorId());
        queryAddressWhenPrescribeVO.setPersonAddress(personAddress);
        return  queryAddressWhenPrescribeVO;
    }

    public QueryAddressWhenPrescribeVO queryAddressWhenPrescribeRestore(String id) throws Exception {
        QueryAddressWhenPrescribeVO queryAddressWhenPrescribeVO = new QueryAddressWhenPrescribeVO();
        QuoteInterrogation quoteInterrogation = quoteInterrogationService.getById(id);
        if (StringUtil.isNotBlank(quoteInterrogation.getConfirmAddress())) {
            queryAddressWhenPrescribeVO.setStatue(1);
        } else {
            queryAddressWhenPrescribeVO.setStatue(0);
        }
        LambdaUpdateWrapper<QuoteInterrogation> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(QuoteInterrogation::getId, id);
        updateWrapper.set(QuoteInterrogation::getAddressDoctorId, null);
        quoteInterrogationService.update(updateWrapper);
        return  queryAddressWhenPrescribeVO;
    }

    public List<ShopVO> getShops(String id, Integer deliveryType) throws Exception {
        QuoteInterrogation quoteInterrogation = quoteInterrogationService.getById(id);
        PharmacyChannelConfig config = pharmacyChannelConfigService.getByChannel(quoteInterrogation.getSource());
        final List<Long> pharmacyIds;
        if (config != null && StrUtil.isNotBlank(config.getMenuIds())) {
            List<PharmacyMenu> menus = pharmacyMenuService.listByIds(Arrays.asList(config.getMenuIds().split(",")));
            pharmacyIds = menus.stream().map(PharmacyMenu::getPharmacyId).collect(Collectors.toList());
        } else {
            // 查询默认目录
            List<PharmacyMenu> menus = pharmacyMenuService.getAllDefault();
            pharmacyIds = menus.stream().map(PharmacyMenu::getPharmacyId).collect(Collectors.toList());
        }

        List<ShopVO> list = new ArrayList<>();
        if (deliveryType == 1) {
            // 同城
            log.info("查询同城配送的药店");
            Pharmacy yf = pharmacyService.getBySource(CodexBase.SOURCE_YF);
            if (pharmacyIds.contains(yf.getId())) {
                if (config != null) {
                    if (config.getAllowOto()) {
                        if (quoteInterrogation.getAddressId() != null) {
                            if(quoteInterrogation.getAddressDoctorId()!=null){
                                quoteInterrogation.setAddressId(quoteInterrogation.getAddressDoctorId());
                            }
                            PersonAddress address = personAddressService.getById(quoteInterrogation.getAddressId());
                            //益丰
                            if (yf != null) {
                                List<YfShop> filteredShops = yfShopService.findPointsWithinDistance(address.getLng(), address.getLat());
                                log.info("益丰医生查药房：{}", JSON.toJSONString(filteredShops));
                                list.addAll(filteredShops.stream().map(ShopVO::new).collect(Collectors.toList()));
                            }
                        }
                    }
                }
            }
            Pharmacy dingdang = pharmacyService.getBySource(CodexBase.SOURCE_DINGDANG);
            if (pharmacyIds.contains(dingdang.getId())) {
                if (config != null) {
                    if (config.getAllowOto()) {
                        if (quoteInterrogation.getAddressId() != null) {
                            if(quoteInterrogation.getAddressDoctorId()!=null){
                                quoteInterrogation.setAddressId(quoteInterrogation.getAddressDoctorId());
                            }
                            PersonAddress address = personAddressService.getById(quoteInterrogation.getAddressId());
                            //叮当
                            if (dingdang != null) {
                                ShopLocationQueryRequest request = ShopLocationQueryRequest.builder()
                                        .longitude(address.getLng())
                                        .latitude(address.getLat())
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
                                            .filter(shop -> shop != null && shop.getShopId() != null && "1".equals(shop.getShopType()))
                                            .collect(Collectors.toMap(
                                                    ShopLocationQueryResponse.ShopInfo::getShopId,
                                                    shop -> shop,
                                                    (oldVal, newVal) -> oldVal
                                            ))
                                            .values()
                                            .stream()
                                            .collect(Collectors.toList());
                                    List<DingDangShop> dingDangShops = distinctShopList.stream().map(DingDangShop::new).collect(Collectors.toList());
                                    dingDangShopService.saveShop(dingDangShops);
                                    log.info("叮当医生查药房：{}", JSON.toJSONString(distinctShopList));
                                    list.addAll(
                                            distinctShopList.stream()
                                                    .map(shopInfo -> new ShopVO(shopInfo,
                                                            dingdang.getId(),
                                                            data.getTypeText()
                                                    ))
                                                    .collect(Collectors.toList())

                                    );
                                }
                            }
                        }
                    }
                }
            }
            if (yf == null && dingdang == null) {
                log.info("dingdang = null");
                return list;
            }
            if (!pharmacyIds.contains(yf.getId()) && !pharmacyIds.contains(dingdang.getId())) {
                log.info("!menuIds.contains(dingdang.getId().toString())");
                return new ArrayList<>();
            }
            return list;
        } else if (deliveryType == 2) {
            // 快递
            // 先添加自有药房
            List<Pharmacy> pharmacies = pharmacyService.list(
                    new LambdaQueryWrapper<Pharmacy>()
                            .eq(Pharmacy::getIsEnabled,true)
            );
            for (Pharmacy pharmacy : pharmacies) {
                // 不展示微保药房，该药房只做备案
                // 不展示微保聚合药房，该药房为虚拟药房，只做同城配送
                // 不展示益丰药房，只做同城配送
                if (pharmacy.getSource() == CodexBase.SOURCE_WEIBAO
                        || pharmacy.getSource() == CodexBase.SOURCE_WEIBAO_AGGREGATE
                        || pharmacy.getSource() == CodexBase.SOURCE_YF
                        || pharmacy.getSource() == CodexBase.SOURCE_JINGDONG
                        || pharmacy.getSource() == CodexBase.SOURCE_DINGDANG) {
                    continue;
                }
                // 不展示未配置的药房
                if (!pharmacyIds.contains(pharmacy.getId())) {
                    continue;
                }
                PharmacyDeliveryConfigVO deliveryConfig = pharmacyDeliveryConfigService.getByPharmacyId(pharmacy.getId());
                if (quoteInterrogation.getAddressId() == null){
                    if (pharmacy.getSource() == CodexBase.SOURCE_YAOFANGWANG){
                        continue;
                    }
                }
                if (quoteInterrogation.getAddressId() == null && quoteInterrogation.getAddressTmpId() == null) {
                    List<ShopAudit> shopAudits = shopAuditService.list(new LambdaQueryWrapper<ShopAudit>()
                            .eq(ShopAudit::getPharmacyId, pharmacy.getId()));
                    if(shopAudits.size() > 0) {
                        ShopAudit shopAudit = shopAudits.get(0);
                        if(shopAudit.getAuditStatus() != 2){
                            list.add(new ShopVO(pharmacy));
                        }
                    } else {
                        list.add(new ShopVO(pharmacy));
                    }
                } else if (quoteInterrogation.getAddressId() != null) {
                    PersonAddress address = personAddressService.getById(quoteInterrogation.getAddressId());
                    if (deliveryConfig.canBeDelivered(address.getLocation())) {
                        List<ShopAudit> shopAudits = shopAuditService.list(new LambdaQueryWrapper<ShopAudit>()
                                .eq(ShopAudit::getPharmacyId, pharmacy.getId()));
                        if(shopAudits.size() > 0) {
                            ShopAudit shopAudit = shopAudits.get(0);
                            if(shopAudit.getAuditStatus() != 2){
                                list.add(new ShopVO(pharmacy));
                            }
                        } else {
                            list.add(new ShopVO(pharmacy));
                        }
                    }
                } else {
                    PersonAddressTmp tmp = personAddressTmpService.getById(quoteInterrogation.getAddressTmpId());
                    String location = TencentApiUtil.address(tmp.getLng(), tmp.getLat());
                    if (deliveryConfig.canBeDelivered(location)) {
                        List<ShopAudit> shopAudits = shopAuditService.list(new LambdaQueryWrapper<ShopAudit>()
                                .eq(ShopAudit::getPharmacyId, pharmacy.getId()));
                        if(shopAudits.size() > 0) {
                            ShopAudit shopAudit = shopAudits.get(0);
                            if(shopAudit.getAuditStatus() != 2){
                                list.add(new ShopVO(pharmacy));
                            }
                        } else {
                            list.add(new ShopVO(pharmacy));
                        }
                    }
                }
            }
            //添加叮当药房
            Pharmacy dingdang = pharmacyService.getBySource(CodexBase.SOURCE_DINGDANG);
            if (pharmacyIds.contains(dingdang.getId())) {
                if (config != null) {
                    if (config.getAllowOto()) {
                        if (quoteInterrogation.getAddressId() != null) {
                            PersonAddress address = personAddressService.getById(quoteInterrogation.getAddressId());
                            //叮当
                            if (dingdang != null) {
                                ShopLocationQueryRequest request = ShopLocationQueryRequest.builder()
                                        .longitude(address.getLng())
                                        .latitude(address.getLat())
                                        .build();
                                DdkyBaseResponse<ShopLocationQueryResponse> response = ddkyShopApiService.queryShopByLocation(request);
                                if (response.isSuccess()) {
                                    ShopLocationQueryResponse data = response.getData();
                                    List<ShopLocationQueryResponse.ShopInfo> allShopList = new ArrayList<>();
                                    List<ShopLocationQueryResponse.ShopInfo> shopInfoList = data.getShopInfoList();
                                    if (shopInfoList != null && !shopInfoList.isEmpty()) {
                                        allShopList.addAll(shopInfoList);
                                    }
                                    ShopLocationQueryResponse.ShopInfo singleShop = data.getShop();
                                    if (singleShop != null) {
                                        allShopList.add(singleShop);
                                    }
                                    List<ShopLocationQueryResponse.ShopInfo> distinctShopList = allShopList.stream()
                                            .filter(shop -> shop != null && shop.getShopId() != null && "2".equals(shop.getShopType()))
                                            .collect(Collectors.toMap(
                                                    ShopLocationQueryResponse.ShopInfo::getShopId,
                                                    shop -> shop,
                                                    (oldVal, newVal) -> oldVal
                                            ))
                                            .values()
                                            .stream()
                                            .collect(Collectors.toList());

                                    log.info("叮当医生查药房：{}", JSON.toJSONString(distinctShopList));
                                    List<DingDangShop> dingDangShops = distinctShopList.stream().map(DingDangShop::new).collect(Collectors.toList());
                                    dingDangShopService.saveShop(dingDangShops);
                                    list.addAll(
                                            distinctShopList.stream()
                                                    .map(shopInfo -> new ShopVO(shopInfo,
                                                            dingdang.getId(),
                                                            data.getTypeText()
                                                    ))
                                                    .collect(Collectors.toList())

                                    );
                                }
                            }
                        }
                    }
                }
            }
            return list;
        }
        throw new ValidationException("配送方式选择异常");
    }

    public List<MedicinalVO> getChineseMedicinals(Long quoteInterrogationId, String name, Integer pageNo, Integer pageSize) {
        log.info("quoteInterrogationId:{}", quoteInterrogationId);
        QuoteInterrogation interrogation = quoteInterrogationService.getById(quoteInterrogationId);
        PharmacyChannelConfig config = pharmacyChannelConfigService.getByChannel(interrogation.getSource());
        List<Object> menuIds;
        if (config != null && StrUtil.isNotBlank(config.getMenuIds())) {
            menuIds = Arrays.asList(config.getMenuIds().split(","));
        } else {
            // 查询默认目录
            List<PharmacyMenu> list = pharmacyMenuService.getAllDefault();
            menuIds = list.stream().map(PharmacyMenu::getId).collect(Collectors.toList());
        }
        Page<MedicinalVO> page = new Page<>(pageNo, pageSize);
        List<MedicinalVO> result = mapper.getMedicinals(name, menuIds, 1, page);

        Map<Integer, PharmacyMenu> map = new HashMap<>();
        for (MedicinalVO medicinal : result) {
            PharmacyMenu menu = map.get(medicinal.getMenuId());
            if (menu == null) {
                menu = pharmacyMenuService.getById(medicinal.getMenuId());
                map.put(medicinal.getMenuId(), menu);
            }

            if (config != null && config.getShowOriginalPrice()) {
                // 展示划线价
                medicinal.calcPriceWithOriginal(menu.getDiscount());
            } else {
                medicinal.calcPriceWithoutOriginal(menu.getDiscount());
            }
        }
        return result;

    }

    public List<MedicinalVO> getWesternMedicinals(Long quoteInterrogationId, String name, Long id, Page<MedicinalVO> page,Long merchantId) {
        QuoteInterrogation interrogation = quoteInterrogationService.getById(quoteInterrogationId);
        PharmacyChannelConfig config = pharmacyChannelConfigService.getByChannel(interrogation.getSource());
        List<Object> menuIds = new ArrayList<>();
        PharmacyMenu menu = pharmacyMenuService.getByConfigAndPharmacyId(config, id);
        menuIds.add(menu.getId());

        List<MedicinalVO> result = mapper.getMedicinals(name, menuIds, 2, page);
        for (MedicinalVO medicinal : result) {
            if(medicinal.getSource() == CodexBase.SOURCE_WEIBAO_AGGREGATE){
                medicinal.setDeliveryType(1);
            }
            if(medicinal.getSource() == CodexBase.SOURCE_DINGDANG){
                DingDangShop dingDangShop =dingDangShopService.getByShopId(merchantId);
                medicinal.setDeliveryType(Integer.valueOf(dingDangShop.getShopType()));
            }
            if (config != null
                    && config.getShowOriginalPrice() != null
                    && config.getShowOriginalPrice()) {
                // 展示划线价
                medicinal.calcPriceWithOriginal(menu.getDiscount());
            } else {
                medicinal.calcPriceWithoutOriginal(menu.getDiscount());
            }
        }
        return result;
    }

    public List<MedicinalVO> getWesternMedicinalsDingDang(Long quoteInterrogationId, String name, Long id, Page<MedicinalVO> page,Long merchantId) {
        QuoteInterrogation interrogation = quoteInterrogationService.getById(quoteInterrogationId);
        PharmacyChannelConfig config = pharmacyChannelConfigService.getByChannel(interrogation.getSource());
        List<Object> menuIds = new ArrayList<>();
        PharmacyMenu menu = pharmacyMenuService.getByConfigAndPharmacyId(config, id);
        menuIds.add(menu.getId());
        List<MedicinalVO> result = mapper.getMedicinalsDingDang(name, String.valueOf(merchantId), page);
        for (MedicinalVO medicinal : result) {
            if(medicinal.getSource() == CodexBase.SOURCE_DINGDANG){
                log.info("dsdsdsdsds11111:{}" + merchantId);
                DingDangShop dingDangShop =dingDangShopService.getByShopId(merchantId);
                medicinal.setDeliveryType(Integer.valueOf(dingDangShop.getShopType()));
            }
            if (config != null
                    && config.getShowOriginalPrice() != null
                    && config.getShowOriginalPrice()) {
                // 展示划线价
                medicinal.calcPriceWithOriginal(menu.getDiscount());
            } else {
                medicinal.calcPriceWithoutOriginal(menu.getDiscount());
            }
        }
        return result;
    }


    public List<MedicinalVO> getWesternMedicinalsYFW(Long quoteInterrogationId, String name, Long id, Page<MedicinalVO> page) {
        QuoteInterrogation interrogation = quoteInterrogationService.getById(quoteInterrogationId);
        PharmacyChannelConfig config = pharmacyChannelConfigService.getByChannel(interrogation.getSource());
        List<Object> menuIds = new ArrayList<>();
        PharmacyMenu menu = pharmacyMenuService.getByConfigAndPharmacyId(config, id);
        menuIds.add(menu.getId());
        List<MedicinalVO> result = mapper.getMedicinalsYFW(name, menuIds, 2, page);
        for (MedicinalVO medicinal : result) {
            if(medicinal.getSource() == CodexBase.SOURCE_WEIBAO_AGGREGATE){
                medicinal.setDeliveryType(1);
            }
            if (config != null
                    && config.getShowOriginalPrice() != null
                    && config.getShowOriginalPrice()) {
                // 展示划线价
                medicinal.calcPriceWithOriginal(menu.getDiscount());
            } else {
                medicinal.calcPriceWithoutOriginal(menu.getDiscount());
            }
        }
        return result;
    }

    public List<MedicinalVO> getWesternMedicinalsYf(Long quoteInterrogationId, String name, Long id, Page<MedicinalVO> page, Long merchantId) throws Exception {
        QuoteInterrogation interrogation = quoteInterrogationService.getById(quoteInterrogationId);
        PharmacyChannelConfig config = pharmacyChannelConfigService.getByChannel(interrogation.getSource());
        List<Object> menuIds = new ArrayList<>();
        PharmacyMenu menu = pharmacyMenuService.getByConfigAndPharmacyId(config, id);
        menuIds.add(menu.getId());
        List<MedicinalVO> result = mapper.getMedicinalsYf(name, 2, page);
        //远程调用益丰-药品价格信息
        List<String> codeList = result.stream()
                .map(MedicinalVO::getCode)
                .collect(Collectors.toList());
        List<PharmacyDataDTO> pharmacyDataDTOS = yfClient.fetchPharmacyData(merchantId,codeList);
        // 过滤本地数据，只保留与远程数据匹配的记录，并更新价格字段
        List<MedicinalVO> filteredRecords = result.stream()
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
                    }
                })
                .collect(Collectors.toList());
        for (MedicinalVO medicinal : filteredRecords) {
            if (config != null
                    && config.getShowOriginalPrice() != null
                    && config.getShowOriginalPrice()) {
                // 展示划线价
                medicinal.calcPriceWithOriginal(menu.getDiscount());
            } else {
                medicinal.calcPriceWithoutOriginal(menu.getDiscount());
            }
            medicinal.setDeliveryType(1);
        }
        return filteredRecords;
    }

    public List<MedicinalVO> calcWeiBaoPrice(List<MedicinalVO> result, String source) {
        Pharmacy pharmacy = pharmacyService.getBySource(CodexBase.SOURCE_WEIBAO);
        PharmacyChannelConfig config = pharmacyChannelConfigService.getByChannel(source);
        PharmacyMenu menu = pharmacyMenuService.getByConfigAndPharmacyId(config, pharmacy.getId());
        for (MedicinalVO medicinal : result) {
            if (config != null
                    && config.getShowOriginalPrice() != null
                    && config.getShowOriginalPrice()) {
                // 展示划线价
                medicinal.calcPriceWithOriginal(menu.getDiscount());
            } else {
                medicinal.calcPriceWithoutOriginal(menu.getDiscount());
            }
        }
        return result;
    }


    public void calcDingDangPrice(Long quoteInterrogationId,
                                               String name,
                                               Long id,
                                               Long merchantId) {
        QuoteInterrogation interrogation = quoteInterrogationService.getById(quoteInterrogationId);
        PharmacyChannelConfig config = pharmacyChannelConfigService.getByChannel(interrogation.getSource());
        PharmacyMenu menu = pharmacyMenuService.getByConfigAndPharmacyId(config, id);
        ShopProductListQueryRequest request = ShopProductListQueryRequest.builder()
                .shopId(Long.valueOf(merchantId))
                .pageNo(1)
                .name(name)
                .pageSize(10)
                .build();
        ddkyShopApiService.queryShopByProductList(request,menu.getId());
    }


    public void calcDingDangPriceSkuId(
                                  String skuId,
                                  Long merchantId) {
        ShopProductListQueryRequest request = ShopProductListQueryRequest.builder()
                .shopId(Long.valueOf(merchantId))
                .skuId(skuId)
                .build();
        ddkyShopApiService.queryShopByProductList(request,null);
    }

    public ShopProductListQueryResponse.ProductInfo calcDingDangPriceSkuIdrealTime(
            String skuId,
            Long merchantId) {
        ShopProductListQueryRequest request = ShopProductListQueryRequest.builder()
                .shopId(Long.valueOf(merchantId))
                .skuId(skuId)
                .build();
        return ddkyShopApiService.calcDingDangPriceSkuIdrealTime(request);
    }



    public List<MedicinalVO> getYfMedicinals(String name ,Long quoteInterrogationId,  Page<MedicinalVO> page) {
        QuoteInterrogation interrogation = quoteInterrogationService.getById(quoteInterrogationId);
        PharmacyChannelConfig config = pharmacyChannelConfigService.getByChannel(interrogation.getSource());
        Pharmacy pharmacy = pharmacyService.getBySource(CodexBase.SOURCE_YF);
        PharmacyMenu menu = pharmacyMenuService.getByConfigAndPharmacyId(config, pharmacy.getId());
        List<Object> menuIds = new ArrayList<>();
        menuIds.add(menu.getId());
        List<MedicinalVO> result = mapper.getMedicinals(name, menuIds, 2, page);
        for (MedicinalVO medicinal : result) {
            if (config != null
                    && config.getShowOriginalPrice() != null
                    && config.getShowOriginalPrice()) {
                // 展示划线价
                medicinal.calcPriceWithOriginal(menu.getDiscount());
            } else {
                medicinal.calcPriceWithoutOriginal(menu.getDiscount());
            }
        }
        return result;
    }

    public MedicinalVO calcWeiBaoPrice(MedicinalVO medicinal, String source) {
        Pharmacy pharmacy = pharmacyService.getBySource(CodexBase.SOURCE_WEIBAO);
        PharmacyChannelConfig config = pharmacyChannelConfigService.getByChannel(source);
        PharmacyMenu menu = pharmacyMenuService.getByConfigAndPharmacyId(config, pharmacy.getId());
        if (config != null
                && config.getShowOriginalPrice() != null
                && config.getShowOriginalPrice()) {
            // 展示划线价
            medicinal.calcPriceWithOriginal(menu.getDiscount());
        } else {
            medicinal.calcPriceWithoutOriginal(menu.getDiscount());
        }
        BigDecimal b = medicinal.getPrice();
        BigDecimal displayPrice = null;
        if (b != null) {
            displayPrice = b;
        }
        if (displayPrice != null) {
            displayPrice = displayPrice.setScale(2, RoundingMode.HALF_UP);
        } else {
            displayPrice = new BigDecimal("0.00");
        }
        medicinal.setDisplayPrice(displayPrice);
        return medicinal;
    }

    public List<MedicinalVO> getAllMedicinals(String channelId,
                                              String name,
                                              Integer medicinalType,
                                              Integer pageNo,
                                              Integer pageSize) {
        PharmacyChannelConfig config = pharmacyChannelConfigService.getByChannel(channelId);
        List<Object> menuIds;
        if (config != null && StrUtil.isNotBlank(config.getMenuIds())) {
            menuIds = Arrays.asList(config.getMenuIds().split(","));
        } else {
            List<PharmacyMenu> menus = pharmacyMenuService.getAllDefault();
            menuIds = menus.stream().map(PharmacyMenu::getId).collect(Collectors.toList());
        }
        List<MedicinalVO> result = mapper.getAllMedicinals(name, medicinalType, menuIds, pageNo, pageSize);
        /**排除益丰药房**/
        result = result.stream()
                .filter(medicinalVO ->
                        medicinalVO.getSource() != CodexBase.SOURCE_YF &&
                        medicinalVO.getSource() != CodexBase.SOURCE_YAOFANGWANG &&
                        medicinalVO.getSource() != CodexBase.SOURCE_JINGDONG &&
                        medicinalVO.getSource() != CodexBase.SOURCE_YUANLI &&
                        medicinalVO.getSource() != CodexBase.SOURCE_QICHENGXING
                )
                .collect(Collectors.toList());

        Map<Integer, PharmacyMenu> map = new HashMap<>();
        for (MedicinalVO medicinal : result) {
            PharmacyMenu menu = map.get(medicinal.getMenuId());
            if (menu == null) {
                menu = pharmacyMenuService.getById(medicinal.getMenuId());
                map.put(medicinal.getMenuId(), menu);
            }
            if (config != null && config.getShowOriginalPrice()) {
                // 展示划线价
                medicinal.calcPriceWithOriginal(menu.getDiscount());
            } else {
                medicinal.calcPriceWithoutOriginal(menu.getDiscount());
            }
        }
        // 管制药品过滤处理
        List<ZeroyDrugControl> zeroyDrugControls = zeroyDrugControlService.list();
        if (zeroyDrugControls != null && !zeroyDrugControls.isEmpty()) {
            result = result.stream()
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

        return result;
    }
}
