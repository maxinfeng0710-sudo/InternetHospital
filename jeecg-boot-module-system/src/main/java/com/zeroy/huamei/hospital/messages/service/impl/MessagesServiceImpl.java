package com.zeroy.huamei.hospital.messages.service.impl;

import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.hospital.messages.entity.Messages;
import com.zeroy.huamei.hospital.messages.mapper.MessagesMapper;
import com.zeroy.huamei.hospital.messages.service.IMessagesService;
import org.springframework.stereotype.Service;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: im_messages
 * @Author: zeroy-cloud
 * @Date:   2022-03-25
 * @Version: V1.0
 */
@Service
@DS("hmService")
public class MessagesServiceImpl extends ServiceImpl<MessagesMapper, Messages> implements IMessagesService {

	@Override
	public int getMsgCountByiidAndUser(String uid, String iid) {
		// TODO Auto-generated method stub
		return count(new LambdaQueryWrapper<Messages>().eq(Messages::getFromId, uid).eq(Messages::getInterrogationId, iid).eq(Messages::getStatus, ConstantUtil.MESSAGE_STATUS_RECEIVE));
	}

}
