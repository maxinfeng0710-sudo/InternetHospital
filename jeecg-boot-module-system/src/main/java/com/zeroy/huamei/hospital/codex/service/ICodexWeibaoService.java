package com.zeroy.huamei.hospital.codex.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.api.weiBao.dto.DeliverySyncDTO;
import com.zeroy.huamei.hospital.api.weiBao.dto.DeliveryTraceDTO;
import com.zeroy.huamei.hospital.api.weiBao.dto.PayNotifyDTO;
import com.zeroy.huamei.hospital.codex.entity.CodexWeibao;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;

import java.util.List;

/**
 * @Description: 微保药品信息表
 * @Author: lty
 * @Date: 2024-01-22
 */
public interface ICodexWeibaoService extends IService<CodexWeibao> {

    IPage<CodexWeibao> queryPageList(CodexQuery codexQuery);

    void add(CodexWeibao codex);

    void edit(CodexWeibao codex);

    List<CodexWeibao> getAllInfoUnUpload();

    //void standardProductUpdate(StandardProductDTO dto) throws Exception;

    void deliverySync(DeliverySyncDTO dto);

    void deliveryTrace(DeliveryTraceDTO dto);

    CodexWeibao getByBaseId(Long codexId);

    void prescriptionPayNotify(PayNotifyDTO dto);

    CodexWeibao getAllInfoById(Long codexId);

    //void saveOrUpdateWeibao(List<CodexWeibao> result);
}
