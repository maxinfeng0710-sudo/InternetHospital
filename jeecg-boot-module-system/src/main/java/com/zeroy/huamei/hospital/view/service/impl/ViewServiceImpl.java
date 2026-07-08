package com.zeroy.huamei.hospital.view.service.impl;

import com.zeroy.huamei.hospital.view.entity.View;
import com.zeroy.huamei.hospital.view.mapper.ViewMapper;
import com.zeroy.huamei.hospital.view.service.IViewService;
import org.springframework.stereotype.Service;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 浏览记录
 * @Author: zeroy-cloud
 * @Date:   2022-03-23
 * @Version: V1.0
 */
@Service
@DS("hmService")
public class ViewServiceImpl extends ServiceImpl<ViewMapper, View> implements IViewService {

}
