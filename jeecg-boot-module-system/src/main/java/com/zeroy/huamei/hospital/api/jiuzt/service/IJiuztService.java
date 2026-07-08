package com.zeroy.huamei.hospital.api.jiuzt.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.api.common.dto.ApiResult;
import com.zeroy.huamei.hospital.api.jiuzt.dto.DeliverySyncParam;
import com.zeroy.huamei.hospital.api.jiuzt.dto.ProductSyncParam;
import com.zeroy.huamei.hospital.codex.entity.CodexJiuzt;

/**
 * @author lty
 */
public interface IJiuztService extends IService<CodexJiuzt> {
    ApiResult.CodeEnum syncLogistics(DeliverySyncParam param);

    ApiResult.CodeEnum syncMedicine(ProductSyncParam param);
}
