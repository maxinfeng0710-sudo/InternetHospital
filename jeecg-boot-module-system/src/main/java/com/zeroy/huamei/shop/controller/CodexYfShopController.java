package com.zeroy.huamei.shop.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.codex.entity.CodexYf;
import com.zeroy.huamei.hospital.codex.query.CalcPriceQuery;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseService;
import com.zeroy.huamei.hospital.codex.service.ICodexYfService;
import com.zeroy.huamei.hospital.pharmacy.entity.Pharmacy;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyChannelConfig;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyMenu;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyChannelConfigService;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyMenuService;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyService;
import com.zeroy.huamei.hospital.zeroyDrugControl.entity.ZeroyDrugControl;
import com.zeroy.huamei.hospital.zeroyDrugControl.service.IZeroyDrugControlService;
import com.zeroy.huamei.shop.vo.ShopVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Description: 益丰商城
 * @Author: qyw
 * @Date: 2024-11-12
 */
@Api(tags = "益丰商城")
@RestController
@RequestMapping("/codexYfShop")
@Slf4j
@AllArgsConstructor
public class CodexYfShopController {

    private final ICodexYfService codexYfService;
    private final IPharmacyChannelConfigService pharmacyChannelConfigService;
    private final IPharmacyMenuService pharmacyMenuService;
    private final IPharmacyService pharmacyService;
    private final IZeroyDrugControlService zeroyDrugControlService;
    private final ICodexBaseService codexBaseService;

    @PostMapping("/calcPrice")
    public Result<?> calcPrice(@RequestBody List<CalcPriceQuery> goods){
        BigDecimal total = BigDecimal.ZERO;
        for (CalcPriceQuery good : goods) {
            if (good.getPrice() == null || good.getCount() == null) {
                return Result.error("价格及数量不可为空！");
            }
            total = total.add(good.getPrice().multiply(good.getCount()));
        }
        return Result.OK(total.toString());
    }

    /**
     * 查询药品类别下的药品
     */
    @AutoLog(value = "查询药品类别下的药品")
    @ApiOperation(value = "查询药品类别下的药品", notes = "查询药品类别下的药品")
    @GetMapping(value = "/listByKey/{channelId}")
    public Result<?> listByKey(@PathVariable("channelId") String channelId,
                               @RequestParam("key") String key,
                               @RequestParam("merchantId") String merchantId,
                               @RequestParam(value = "page",defaultValue = "1") Integer page,
                               @RequestParam(value = "pagesize",defaultValue = "10") Integer pagesize) throws IOException {
        codexBaseService.controlCategoryShop(key);
        Pharmacy yf = pharmacyService.geYf();
        PharmacyChannelConfig config = pharmacyChannelConfigService.getByChannel(channelId);
        PharmacyMenu menu = pharmacyMenuService.getByConfigAndPharmacyId(config, yf.getId());
        CodexQuery codexQuery = new CodexQuery();
        codexQuery.setPageNo(page);
        codexQuery.setPageSize(pagesize);
        codexQuery.setKey(key);
        codexQuery.setMinStock(1);
        codexQuery.setGoodsState(1);
        codexQuery.setMerchantId(Long.valueOf(merchantId));
        IPage<CodexYf> pageList = codexYfService.queryPageList(codexQuery);
        IPage<ShopVO> result = new Page<>(pageList.getCurrent(), pageList.getSize(), pageList.getTotal(), pageList.isSearchCount());
        List<ShopVO> records = pageList.getRecords().stream().map(ShopVO::new).collect(Collectors.toList());
        for (ShopVO record : records) {
            record.setShopId(yf.getId());
            if (config != null && config.getShowOriginalPrice()) {
                record.setOriginalPrice(record.getPrice());
                record.setPrice(record.getOriginalPrice().multiply(new BigDecimal(menu.getDiscount())).divide(new BigDecimal("100"), 2, RoundingMode.DOWN));
            } else {
                record.setPrice(record.getPrice().multiply(new BigDecimal(menu.getDiscount())).divide(new BigDecimal("100"), 2, RoundingMode.DOWN));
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
        return Result.OK(result);
    }

}
