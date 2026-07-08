package com.zeroy.huamei.hospital.api.common.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.api.common.dto.OpenApiResult;
import com.zeroy.huamei.hospital.api.common.entity.OpenApiChannel;
import com.zeroy.huamei.hospital.api.common.exception.OpenApiException;
import com.zeroy.huamei.hospital.api.common.mapper.OpenApiChannelMapper;
import com.zeroy.huamei.hospital.api.common.service.IOpenApiChannelService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@DS("hmService")
@RequiredArgsConstructor
public class OpenApiChannelServiceImpl extends ServiceImpl<OpenApiChannelMapper, OpenApiChannel> implements IOpenApiChannelService {

    @Override
    public OpenApiChannel getByAppId(String appId) throws OpenApiException {
        OpenApiChannel channel = this.getOne(new LambdaQueryWrapper<OpenApiChannel>().eq(OpenApiChannel::getAppId, appId));
        if (channel == null) {
            throw new OpenApiException(OpenApiResult.CODE_FAIL_APPID_NOT_EXIST);
        }
        return channel;
    }

}
