package com.zeroy.huamei.hospital.publish.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zeroy.huamei.hospital.publish.entity.Publish;
import com.zeroy.huamei.hospital.publish.mapper.PublishMapper;
import com.zeroy.huamei.hospital.publish.service.IPublishService;
import org.springframework.stereotype.Service;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.List;

/**
 * @Description: 医院动态
 * @Author: zeroy-cloud
 * @Date:   2021-07-13
 * @Version: V1.0
 */
@Service
@DS("hmService")
public class PublishServiceImpl extends ServiceImpl<PublishMapper, Publish> implements IPublishService {

    @Override
    public List<Publish> getPublishList(Long hospitalId, String type, Integer page, Integer pageSize) {
        return this.list(
                new LambdaQueryWrapper<Publish>()
                        .eq(Publish::getType, type)
                        .eq(Publish::getInstitutionId, hospitalId)
                        .eq(Publish::getStatus, Publish.STATUS_PUBLISHED)
                        .orderByDesc(Publish::getCreateTime)
                        .last(" limit " + (page - 1) * pageSize + "," + pageSize)
        );
    }
}
