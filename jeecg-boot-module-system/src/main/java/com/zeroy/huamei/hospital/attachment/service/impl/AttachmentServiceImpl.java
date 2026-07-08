package com.zeroy.huamei.hospital.attachment.service.impl;

import com.zeroy.huamei.hospital.attachment.entity.Attachment;
import com.zeroy.huamei.hospital.attachment.mapper.AttachmentMapper;
import com.zeroy.huamei.hospital.attachment.service.IAttachmentService;
import org.springframework.stereotype.Service;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 轮播图
 * @Author: zeroy-cloud
 * @Date:   2021-07-04
 * @Version: V1.0
 */
@Service
@DS("hmService")
public class AttachmentServiceImpl extends ServiceImpl<AttachmentMapper, Attachment> implements IAttachmentService {

}
