package com.zeroy.huamei.hospital.codex.service.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.codex.entity.*;
import com.zeroy.huamei.hospital.codex.mapper.*;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseFileService;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseService;
import com.zeroy.huamei.hospital.pharmacy.entity.Pharmacy;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyChannelConfig;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyMenu;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyChannelConfigService;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyMenuService;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyService;
import com.zeroy.huamei.hospital.rpc.jiuzt.JiuztMallClient;
import com.zeroy.huamei.hospital.rpc.jiuzt.entity.JiuztPrescription;
import com.zeroy.huamei.hospital.rpc.jiuzt.entity.JiuztPrescriptionSku;
import com.zeroy.huamei.hospital.zeroyDrugControl.entity.ZeroyDrugControl;
import com.zeroy.huamei.hospital.zeroyDrugControl.service.IZeroyDrugControlService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.api.vo.Result;
import org.springframework.stereotype.Service;

import javax.validation.ValidationException;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: 药品基本信息表
 * @Author: lty
 * @Date: 2022-09-13
 */
@Slf4j
@Service
@DS("hmService")
@RequiredArgsConstructor
public class CodexBaseServiceImpl extends ServiceImpl<CodexBaseMapper, CodexBase> implements ICodexBaseService {

    private final CodexJiuztMapper codexJiuztMapper;
    private final CodexQianbsMapper codexQianbsMapper;
    private final CodexFusxMapper codexFusxMapper;
    private final CodexRenzMapper codexRenzMapper;
    private final CodexMukMapper codexMukMapper;
    private final CodexHfqcMapper codexHfqcMapper;
    private final CodexYfMapper codexYfMapper;
    private final CodexWeibaoMapper codexWeibaoMapper;
    private final ICodexBaseFileService codexBaseFileService;
    private final JiuztMallClient jiuztMallService;
    private final IPharmacyService pharmacyService;
    private final IPharmacyMenuService pharmacyMenuService;
    private final IPharmacyChannelConfigService pharmacyChannelConfigService;
    private final IZeroyDrugControlService zeroyDrugControlService;
    private final CodexJingDongWzMapper codexJingDongWzMapper;
    private final CodexQiChengXingMapper codexQiChengXingMapper;
    private final CodexYaoFangWangMapper codexYaoFangWangMapper;
    private final CodexDingDangMapper codexDingDangMapper;

    @Override
    public Result<?> sync(CodexBase codexBase) {
        codexBase = this.getById(codexBase.getId());
        // 微保的情况，id传过来的并不是codexBaseId，而是codex_weibao_temp的id
        if (codexBase == null) {
            return Result.OK();
        }
        if (codexBase.getSource() == CodexBase.SOURCE_JIUZT) {
            CodexJiuzt codexJiuzt = codexJiuztMapper.selectByBaseCodexId(codexBase.getId());
            List<CodexJiuzt> codexJiuztList = new ArrayList<>();
            codexJiuztList.add(codexJiuzt);
            JiuztPrescription jiuztPrescription = jiuztMallService.getSku(codexJiuztList);
            List<JiuztPrescriptionSku> skus = jiuztPrescription.getSkus();
            if (skus==null || skus.size() != 1) {
                log.error("查询药品库存信息异常");
                log.error("本地药品：" + codexJiuzt.toString());
                return Result.error("未查询到该药品！");
            }
            JiuztPrescriptionSku sku = skus.get(0);

            codexBase.updateInfo(sku);
            this.updateById(codexBase);

            if (sku.getStock().compareTo(BigDecimal.ZERO) > 0) {
                return Result.OK();
            } else {
                return Result.error(codexJiuzt.getGeneralName() + " 药品数量超出最大库存");
            }
        } else if (codexBase.getSource() == CodexBase.SOURCE_QIANBS
                || codexBase.getSource() == CodexBase.SOURCE_FUSX
                || codexBase.getSource() == CodexBase.SOURCE_RENZ
                || codexBase.getSource() == CodexBase.SOURCE_MUK
                || codexBase.getSource() == CodexBase.SOURCE_HFQC
                || codexBase.getSource() == CodexBase.SOURCE_YF
                || codexBase.getSource() == CodexBase.SOURCE_YUANLI
                || codexBase.getSource() == CodexBase.SOURCE_QICHENGXING
                ||codexBase.getSource() == CodexBase.SOURCE_YAOFANGWANG) {
            // 需要检验库存
            if (codexBase.getStock().compareTo(BigDecimal.ZERO) > 0) {
                return Result.OK();
            } else {
                return Result.error(codexBase.getGeneralName() + " 药品数量超出最大库存");
            }
        }
        return Result.OK();
    }

    @Override
    public void off(List<CodexJiuzt> codexList) {
        if (codexList == null || codexList.size() == 0) {
            return;
        }
        List<Long> baseIds = codexList.stream().map(CodexJiuzt::getBaseId).collect(Collectors.toList());
        this.update(
                new LambdaUpdateWrapper<CodexBase>()
                        .in(CodexBase::getId,baseIds)
                        .set(CodexBase::getIsEnabled,false)
                        .set(CodexBase::getIsUpload,false)
        );
    }

    @Override
    public void on(List<CodexJiuzt> codexList) {
        if (codexList == null || codexList.size() == 0) {
            return;
        }
        List<Long> baseIds = codexList.stream().map(CodexJiuzt::getBaseId).collect(Collectors.toList());
        this.update(
                new LambdaUpdateWrapper<CodexBase>()
                        .in(CodexBase::getId,baseIds)
                        .set(CodexBase::getIsEnabled,true)
                        .set(CodexBase::getIsUpload,false)
        );
    }

    @Override
    public void updateByBaseId(CodexJiuzt codexJiuzt) {
        LambdaUpdateWrapper<CodexBase> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(CodexBase::getId, codexJiuzt.getBaseId());
        updateWrapper.set(CodexBase::getGeneralName, codexJiuzt.getGeneralName());
        updateWrapper.set(CodexBase::getCustomNo, codexJiuzt.getCustomNo());
        updateWrapper.set(CodexBase::getProductArea, codexJiuzt.getProductArea());
        updateWrapper.set(CodexBase::getApprovalNumber, codexJiuzt.getApprovalNumber());
        updateWrapper.set(CodexBase::getSpec, codexJiuzt.getSpec());
        updateWrapper.set(CodexBase::getSource, codexJiuzt.getSource());
        updateWrapper.set(CodexBase::getUpdateTime, new Date());
        updateWrapper.set(CodexBase::getMedicinalType, codexJiuzt.getMedicinalType());
        updateWrapper.set(CodexBase::getIsEnabled, codexJiuzt.getIsEnabled());
        updateWrapper.set(CodexBase::getIsUpload, false);
        this.update(updateWrapper);
    }

    @Override
    public CodexJiuzt getJiuztByBaseId(Long id) {
        return codexJiuztMapper.selectOne(new LambdaQueryWrapper<CodexJiuzt>().eq(CodexJiuzt::getBaseId, id));
    }

    @Override
    public CodexQianbs getQianbsByBaseId(Long id) {
        return codexQianbsMapper.selectOne(new LambdaQueryWrapper<CodexQianbs>().eq(CodexQianbs::getBaseId, id));
    }

    @Override
    public CodexYaoFangWang getCodexYaoFangWangByBaseId(Long id) {
        return codexYaoFangWangMapper.selectOne(new LambdaQueryWrapper<CodexYaoFangWang>().eq(CodexYaoFangWang::getBaseId, id));
    }

    @Override
    public CodexDingDang getDingDangByBaseId(Long id) {
        return codexDingDangMapper.selectOne(new LambdaQueryWrapper<CodexDingDang>().eq(CodexDingDang::getBaseId, id));
    }

    @Override
    public boolean reduceStock(Long id, BigDecimal count) {
        CodexBase codexBase = this.getById(id);
        if (codexBase.getStock().compareTo(count) < 0) {
            return false;
        }
        codexBase.setStock(codexBase.getStock().subtract(count));
        this.updateById(codexBase);
        return true;
    }

    @Override
    public void recoverStock(String id, Integer goodsCount) {
        CodexBase codexBase = this.getById(id);
        codexBase.setStock(codexBase.getStock().add(new BigDecimal(goodsCount)));
        this.updateById(codexBase);
    }

    @Override
    public boolean stockEnough(Long id, BigDecimal totalDose) {
        CodexBase codexBase = this.getById(id);
        return codexBase.getStock().compareTo(totalDose) >= 0;
    }

    @Override
    public CodexFusx getFusxByBaseId(Long id) {
        return codexFusxMapper.selectOne(new LambdaQueryWrapper<CodexFusx>().eq(CodexFusx::getBaseId, id));
    }

    @Override
    public CodexRenz getRenzByBaseId(Long id) {
        return codexRenzMapper.selectOne(new LambdaQueryWrapper<CodexRenz>().eq(CodexRenz::getBaseId, id));
    }

    @Override
    public CodexMuk getMukByBaseId(Long id) {
        return codexMukMapper.selectOne(new LambdaQueryWrapper<CodexMuk>().eq(CodexMuk::getBaseId, id));
    }

    @Override
    public CodexHfqc getHfqcByBaseId(Long id) {
        return codexHfqcMapper.selectOne(new LambdaQueryWrapper<CodexHfqc>().eq(CodexHfqc::getBaseId, id));
    }

    @Override
    public CodexYf getYfByBaseId(Long id) {
        return codexYfMapper.selectOne(new LambdaQueryWrapper<CodexYf>().eq(CodexYf::getBaseId, id));
    }

    @Override
    public CodexJingDongWz getJdByBaseId(Long id) {
        return codexJingDongWzMapper.selectOne(new LambdaQueryWrapper<CodexJingDongWz>().eq(CodexJingDongWz::getBaseId, id));
    }

    @Override
    public CodexWeibao saveWeiBao(CodexWeibao codexWeibao, String source) {
        CodexWeibao result = null;
        Pharmacy pharmacy = pharmacyService.getBySource(CodexBase.SOURCE_WEIBAO);
        PharmacyChannelConfig config = pharmacyChannelConfigService.getByChannel(source);
        List<PharmacyMenu> menus = pharmacyMenuService.listByPharmacyId(pharmacy.getId());

        Map<Integer, CodexWeibao> map = new HashMap<>();

        List<CodexWeibao> old = codexWeibaoMapper.selectList(
                new LambdaQueryWrapper<CodexWeibao>()
                        .eq(CodexWeibao::getProductCode, codexWeibao.getProductCode())
        );
        if (old.size() > 0) {
            List<CodexBase> bases = this.listByIds(old.stream().map(CodexWeibao::getBaseId).collect(Collectors.toList()));
            for (CodexBase basis : bases) {
                if (!map.containsKey(basis.getMenuId())) {
                    map.put(basis.getMenuId(), this.getWeibaoByBaseId(basis.getId()));
                }
            }
        }

        for (PharmacyMenu menu : menus) {
            CodexWeibao weibao = JSONObject.parseObject(JSONObject.toJSONString(codexWeibao), CodexWeibao.class);
            if (!map.containsKey(menu.getId())) {
                CodexBase codexBase = new CodexBase(weibao);
                codexBase.setMenuId(menu.getId());
                this.save(codexBase);

                codexWeibaoMapper.insert(weibao);

                List<CodexBaseFile> list = new ArrayList<>();
                if (weibao.getListIcon() != null) {
                    for (String filePath : weibao.getListIcon().split(",")) {
                        CodexBaseFile file = new CodexBaseFile(codexBase.getId(), filePath, CodexBaseFile.TYPE_TITLE);
                        list.add(file);
                    }
                }
                if (weibao.getImages() != null) {
                    for (String filePath : weibao.getImages().split(",")) {
                        CodexBaseFile file = new CodexBaseFile(codexBase.getId(), filePath, CodexBaseFile.TYPE_DETAIL);
                        list.add(file);
                    }
                }
                if (weibao.getMerchantIcon() != null) {
                    for (String filePath : weibao.getMerchantIcon().split(",")) {
                        CodexBaseFile file = new CodexBaseFile(codexBase.getId(), filePath, CodexBaseFile.TYPE_SHOP);
                        list.add(file);
                    }
                }
                codexBaseFileService.saveBatch(list);
            } else {
                weibao.setId(map.get(menu.getId()).getId());
                weibao.setBaseId(map.get(menu.getId()).getBaseId());
                codexWeibaoMapper.updateById(weibao);
                CodexBase codexBase = new CodexBase(weibao);
                this.updateById(codexBase);
            }

            if (config != null && StrUtil.isNotBlank(config.getMenuIds())) {
                String[] menuIds = config.getMenuIds().split(",");
                for (String menuId : menuIds) {
                    if (menuId.equals(menu.getId().toString())) {
                        result = weibao;
                        break;
                    }
                }
            } else {
                if (menu.getIsDefault()) {
                    result = weibao;
                }
            }

        }
        return result;
    }

    @Override
    public CodexWeibao getWeibaoByBaseId(Long id) {
        return codexWeibaoMapper.selectOne(new LambdaQueryWrapper<CodexWeibao>().eq(CodexWeibao::getBaseId, id));
    }

    @Override
    public List<CodexWeibao> listWeibaoByBaseId(List<Long> ids) {
        return codexWeibaoMapper.selectList(new LambdaQueryWrapper<CodexWeibao>().in(CodexWeibao::getBaseId, ids));
    }

    @Override
    public List<String> listTypesByMenu(PharmacyMenu menu, Integer source) {
        return this.getBaseMapper().listTypes(menu.getId(), source);
    }

    @Override
    public List<String> listTypesByYfMenu(PharmacyMenu menu, Integer source) {
        return this.getBaseMapper().listYfTypes(menu.getId(), source);
    }

    @Override
    public Result<?> controlCategory(String name) {
        if(StringUtils.isNotBlank(name)) {
            List<ZeroyDrugControl> zeroyDrugControls = zeroyDrugControlService.list(new LambdaQueryWrapper<ZeroyDrugControl>().eq(ZeroyDrugControl::getProductName, name));
            if (zeroyDrugControls.size() > 0) {
                ZeroyDrugControl zeroyDrugControl = zeroyDrugControls.get(0);
                if("网络禁售药品".equals(zeroyDrugControl.getControlCategory())){
                    throw new ValidationException(" 禁止添加网络禁售药品");
                } else {
                    throw new ValidationException("该品为[" + zeroyDrugControl.getControlCategory() + "],禁止线上开方");
                }
            }
        }
        return Result.OK();
    }

    @Override
    public Result<?> controlCategoryShop(String name) {
        if(StringUtils.isNotBlank(name)) {
            List<ZeroyDrugControl> zeroyDrugControls = zeroyDrugControlService.list(new LambdaQueryWrapper<ZeroyDrugControl>().eq(ZeroyDrugControl::getProductName, name));
            if (zeroyDrugControls.size() > 0) {
                throw new ValidationException(" 禁止添加网络禁售药品");
            }
        }
        return Result.OK();
    }

    @Override
    public CodexQiChengXing getQcxByBaseId(Long id) {
        return codexQiChengXingMapper.selectOne(new LambdaQueryWrapper<CodexQiChengXing>().eq(CodexQiChengXing::getBaseId, id));
    }
}
