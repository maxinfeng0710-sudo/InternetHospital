package com.zeroy.huamei.hospital.messages.service.impl;

import com.zeroy.huamei.hospital.messages.entity.ImMessagefile;
import com.zeroy.huamei.hospital.messages.mapper.ImMessagefileMapper;
import com.zeroy.huamei.hospital.messages.service.IImMessagefileService;
import org.springframework.stereotype.Service;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 消息文件
 * @Author: zeroy-cloud
 * @Date:   2022-03-26
 * @Version: V1.0
 */
@Service
@DS("hmService")
public class ImMessagefileServiceImpl extends ServiceImpl<ImMessagefileMapper, ImMessagefile> implements IImMessagefileService {

}
