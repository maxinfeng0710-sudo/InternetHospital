package com.zeroy.huamei.hospital.publish.service;

import com.zeroy.huamei.hospital.publish.entity.Publish;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @Description: 医院动态
 * @Author: zeroy-cloud
 * @Date:   2021-07-13
 * @Version: V1.0
 */
public interface IPublishService extends IService<Publish> {

    List<Publish> getPublishList(Long hospitalId, String type, Integer page, Integer pageSize);
}
