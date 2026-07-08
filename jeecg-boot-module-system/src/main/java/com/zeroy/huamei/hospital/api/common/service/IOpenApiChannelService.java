package com.zeroy.huamei.hospital.api.common.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.api.common.entity.OpenApiChannel;
import com.zeroy.huamei.hospital.api.common.exception.OpenApiException;

public interface IOpenApiChannelService extends IService<OpenApiChannel> {
    OpenApiChannel getByAppId(String appId) throws OpenApiException;
}
