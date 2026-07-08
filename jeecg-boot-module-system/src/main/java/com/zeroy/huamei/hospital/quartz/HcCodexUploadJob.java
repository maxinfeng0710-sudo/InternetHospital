package com.zeroy.huamei.hospital.quartz;

import com.zeroy.huamei.hospital.codex.entity.*;
import com.zeroy.huamei.hospital.codex.service.*;
import com.zeroy.huamei.hospital.inter.service.HealthCommissionBaseService;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyMenu;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyMenuService;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 药品上传监管定时任务
 *
 * @author lty
 */
@Slf4j
@Component("hcCodexUploadJob")
@AllArgsConstructor
public class HcCodexUploadJob {

    private final HealthCommissionBaseService commissionBaseService;
    private final ICodexQianbsService codexQianbsService;
    private final ICodexYaoFangWangService codexYaoFangWangService;
    private final ICodexYuanLiService codexYuanLiService;
    private final ICodexWeibaoService codexWeibaoService;
    private final ICodexBaseService codexBaseService;
    private final IPharmacyMenuService pharmacyMenuService;
    private final IPharmacyService pharmacyService;
    private final ICodexWeibaoAggregateService codexWeibaoAggregateService;
    private final ICodexYfService codexYfService;
    private final ICodexJingDongWzService codexJingDongWzService;
    private final ICodexShuWeiKangService codexShuWeiKangService;
    private final ICodexQiChengXingService codexQiChengXingService;
    private final ICodexDingDangService dingDangService;

    /**
     * 定时任务上传药品到监管接口，每6小时一次
     */
    @Scheduled(cron = "0 0 0/6 * * ? ")
    public void codexUploadToHc() {
        log.info("codexUploadToHc开始执行");

        // 仟佰岁药品备案
        List<CodexQianbs> qianbsList = codexQianbsService.getAllInfoUnUpload();
        if (qianbsList.size() != 0) {
            // 挑选出需要备案的。code相同的不同折扣目录，只备案默认目录的
            Map<String, CodexQianbs> backMap = new HashMap<>();
            PharmacyMenu defaultMenu = pharmacyMenuService.getDefaultByPharmacy(pharmacyService.getBySource(CodexBase.SOURCE_QIANBS).getId());
            for (CodexQianbs codex : qianbsList) {
                if (backMap.containsKey(codex.getCode())) {
                    // 默认目录备案优先级最高
                    if (Objects.equals(codex.getMenuId(), defaultMenu.getId())) {
                        backMap.put(codex.getCode(), codex);
                    }
                } else {
                    backMap.put(codex.getCode(), codex);
                }
            }

            boolean back = commissionBaseService.uploadDrugCatalogueQianbs(new ArrayList<>(backMap.values()));
            if (!back) {
                log.error("仟佰岁药品备案失败");
            }
            List<CodexBase> baseList = qianbsList.stream().map(a -> new CodexBase(a.getBaseId(), true)).collect(Collectors.toList());
            codexBaseService.updateBatchById(baseList);
        }

        // 药房网药品备案
        List<CodexYaoFangWang> codexYaoFangWangList = codexYaoFangWangService.getAllInfoUnUpload();
        if (codexYaoFangWangList.size() != 0) {
            // 挑选出需要备案的。code相同的不同折扣目录，只备案默认目录的
            Map<String, CodexYaoFangWang> backMap = new HashMap<>();
            PharmacyMenu defaultMenu = pharmacyMenuService.getDefaultByPharmacy(pharmacyService.getBySource(CodexBase.SOURCE_YAOFANGWANG).getId());
            for (CodexYaoFangWang codex : codexYaoFangWangList) {
                if (backMap.containsKey(codex.getCode())) {
                    // 默认目录备案优先级最高
                    if (Objects.equals(codex.getMenuId(), defaultMenu.getId())) {
                        backMap.put(codex.getCode(), codex);
                    }
                } else {
                    backMap.put(codex.getCode(), codex);
                }
            }

            boolean back = commissionBaseService.uploadDrugCatalogueYaoFangWang(new ArrayList<>(backMap.values()));
            if (!back) {
                log.error("药房网药品备案失败");
            }
            List<CodexBase> baseList = codexYaoFangWangList.stream().map(a -> new CodexBase(a.getBaseId(), true)).collect(Collectors.toList());
            codexBaseService.updateBatchById(baseList);
        }

        // 原力药品备案
        List<CodexYuanLi> yuanliList = codexYuanLiService.getAllInfoUnUpload();
        if (yuanliList.size() != 0) {
            // 挑选出需要备案的。code相同的不同折扣目录，只备案默认目录的
            Map<String, CodexYuanLi> backMap = new HashMap<>();
            PharmacyMenu defaultMenu = pharmacyMenuService.getDefaultByPharmacy(pharmacyService.getBySource(CodexBase.SOURCE_YUANLI).getId());
            for (CodexYuanLi codex : yuanliList) {
                if (backMap.containsKey(codex.getCode())) {
                    // 默认目录备案优先级最高
                    if (Objects.equals(codex.getMenuId(), defaultMenu.getId())) {
                        backMap.put(codex.getCode(), codex);
                    }
                } else {
                    backMap.put(codex.getCode(), codex);
                }
            }

            boolean back = commissionBaseService.uploadDrugCatalogueYuanLi(new ArrayList<>(backMap.values()));
            if (!back) {
                log.error("原力药品备案失败");
            }
            List<CodexBase> baseList = qianbsList.stream().map(a -> new CodexBase(a.getBaseId(), true)).collect(Collectors.toList());
            codexBaseService.updateBatchById(baseList);
        }

        //益丰药品备案
        List<CodexYf> codexYf = codexYfService.getAllInfoUnUpload();
        if (codexYf.size() != 0) {
            // 挑选出需要备案的。code相同的不同折扣目录，只备案默认目录的
            Map<String, CodexYf> backMap = new HashMap<>();
            PharmacyMenu defaultMenu = pharmacyMenuService.getDefaultByPharmacy(pharmacyService.getBySource(CodexBase.SOURCE_YF).getId());
            for (CodexYf codex : codexYf) {
                if (backMap.containsKey(codex.getCode())) {
                    // 默认目录备案优先级最高
                    if (Objects.equals(codex.getMenuId(), defaultMenu.getId())) {
                        backMap.put(codex.getCode(), codex);
                    }
                } else {
                    backMap.put(codex.getCode(), codex);
                }
            }
            boolean back = commissionBaseService.uploadDrugCatalogueYf(new ArrayList<>(backMap.values()));
            if (!back) {
                log.error("益丰药品备案失败");
            }
            List<CodexBase> baseList = codexYf.stream().map(a -> new CodexBase(a.getBaseId(), true)).collect(Collectors.toList());
            codexBaseService.updateBatchById(baseList);
        }

        //叮当药品备案
        List<CodexDingDang> codexDingDangs = dingDangService.getAllInfoUnUpload();
        if (codexDingDangs.size() != 0) {
            // 挑选出需要备案的。code相同的不同折扣目录，只备案默认目录的
            Map<String, CodexDingDang> backMap = new HashMap<>();
            PharmacyMenu defaultMenu = pharmacyMenuService.getDefaultByPharmacy(pharmacyService.getBySource(CodexBase.SOURCE_DINGDANG).getId());
            for (CodexDingDang codex : codexDingDangs) {
                if (backMap.containsKey(codex.getCode())) {
                    // 默认目录备案优先级最高
                    if (Objects.equals(codex.getMenuId(), defaultMenu.getId())) {
                        backMap.put(codex.getCode(), codex);
                    }
                } else {
                    backMap.put(codex.getCode(), codex);
                }
            }
            boolean back = commissionBaseService.uploadDrugCatalogueDingDang(new ArrayList<>(backMap.values()));
            if (!back) {
                log.error("叮当药品备案失败");
            }
            List<CodexBase> baseList = codexDingDangs.stream().map(a -> new CodexBase(a.getBaseId(), true)).collect(Collectors.toList());
            codexBaseService.updateBatchById(baseList);
        }

//        数维康药品备案
        List<CodexShuWeiKang> codexShuWeiKangs = codexShuWeiKangService.getAllInfoUnUpload();
        if (codexShuWeiKangs.size() != 0) {
            Map<String, CodexShuWeiKang> backMap = new HashMap<>();
            PharmacyMenu defaultMenu = pharmacyMenuService.getDefaultByPharmacy(pharmacyService.getBySource(CodexBase.SOURCE_SHUWEIKANG).getId());
            for (CodexShuWeiKang codex : codexShuWeiKangs) {
                if (backMap.containsKey(codex.getCode())) {
                    // 默认目录备案优先级最高
                    if (Objects.equals(codex.getMenuId(), defaultMenu.getId())) {
                        backMap.put(codex.getCode(), codex);
                    } else {
                        backMap.put(codex.getCode(), codex);
                    }
                }
            }

            boolean back = commissionBaseService.uploadDrugCatalogueShuWeiKang(new ArrayList<>(backMap.values()));
            if (!back) {
                log.error("数维康药品备案失败");
            }
            List<CodexBase> baseList = codexShuWeiKangs.stream().map(a -> new CodexBase(a.getBaseId(), true)).collect(Collectors.toList());
            codexBaseService.updateBatchById(baseList);
        }

//        启程星药品备案
        List<CodexQiChengXing> codexQiChengXings = codexQiChengXingService.getAllInfoUnUpload();
        if (codexQiChengXings.size() != 0) {
            Map<String, CodexQiChengXing> backMap = new HashMap<>();
            PharmacyMenu defaultMenu = pharmacyMenuService.getDefaultByPharmacy(pharmacyService.getBySource(CodexBase.SOURCE_QICHENGXING).getId());
            for (CodexQiChengXing codex : codexQiChengXings) {
                if (backMap.containsKey(codex.getCode())) {
                    // 默认目录备案优先级最高
                    if (Objects.equals(codex.getMenuId(), defaultMenu.getId())) {
                        backMap.put(codex.getCode(), codex);
                    } else {
                        backMap.put(codex.getCode(), codex);
                    }
                }
            }

            boolean back = commissionBaseService.uploadDrugCatalogueQiChengXing(new ArrayList<>(backMap.values()));
            if (!back) {
                log.error("启程星药品备案失败");
            }
            List<CodexBase> baseList = codexQiChengXings.stream().map(a -> new CodexBase(a.getBaseId(), true)).collect(Collectors.toList());
            codexBaseService.updateBatchById(baseList);
        }
    }

}
