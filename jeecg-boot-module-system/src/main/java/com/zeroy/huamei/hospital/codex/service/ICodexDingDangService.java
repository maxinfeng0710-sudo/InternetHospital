package com.zeroy.huamei.hospital.codex.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.codex.entity.CodexDingDang;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.ShopBaseProductListQueryResponse;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.ShopProductListQueryResponse;

import java.util.List;
/**
 * @Description: 叮当药品信息表
 * @Author: qyw
 * @Date: 2026-03-16
 */
public interface ICodexDingDangService extends IService<CodexDingDang> {

    IPage<CodexDingDang> queryPageList(CodexQuery codexQuery);

    void importPharmaceuticals(List<ShopBaseProductListQueryResponse.ProductInfo> productInfos,Integer menuId,List<ShopProductListQueryResponse.ProductInfo> rows,Long shopId);

    List<CodexDingDang> getAllInfoUnUpload();

    CodexDingDang getAllInfoById(Long codexId);

    CodexDingDang getAllInfoById(String codexId);


    CodexDingDang getByCodeAndMenuIdInformation(String code);

    void prescriptionPayNotify(String outTradeNo);
}
