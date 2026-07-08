package com.zeroy.huamei.hospital.codex.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.codex.entity.*;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyMenu;
import org.jeecg.common.api.vo.Result;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Description: 药品基本信息表
 * @Author: lty
 * @Date: 2022-09-13
 */
public interface ICodexBaseService extends IService<CodexBase> {

    Result<?> sync(CodexBase codexBase);

    void off(List<CodexJiuzt> offCodexList);

    void on(List<CodexJiuzt> updateCodexList);

    void updateByBaseId(CodexJiuzt codexJiuzt);

    CodexJiuzt getJiuztByBaseId(Long id);

    CodexQianbs getQianbsByBaseId(Long id);

    CodexYaoFangWang getCodexYaoFangWangByBaseId(Long id);

    CodexDingDang getDingDangByBaseId(Long id);

    boolean reduceStock(Long id, BigDecimal count);

    boolean stockEnough(Long codexId, BigDecimal totalDose);

    CodexFusx getFusxByBaseId(Long id);

    void recoverStock(String bizId, Integer goodsCount);

    CodexRenz getRenzByBaseId(Long id);

    CodexMuk getMukByBaseId(Long id);

    CodexHfqc getHfqcByBaseId(Long id);

    CodexYf getYfByBaseId(Long id);

    CodexWeibao saveWeiBao(CodexWeibao codexWeibao, String source);

    CodexWeibao getWeibaoByBaseId(Long id);

    List<CodexWeibao> listWeibaoByBaseId(List<Long> ids);

    List<String> listTypesByMenu(PharmacyMenu menu, Integer source);

    List<String> listTypesByYfMenu(PharmacyMenu menu, Integer source);

    Result<?> controlCategory(String name);

    CodexJingDongWz getJdByBaseId(Long id);

    Result<?> controlCategoryShop(String name);

    CodexQiChengXing getQcxByBaseId(Long id);
}
