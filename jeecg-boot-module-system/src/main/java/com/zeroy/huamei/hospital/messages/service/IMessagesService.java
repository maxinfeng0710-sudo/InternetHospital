package com.zeroy.huamei.hospital.messages.service;

import com.zeroy.huamei.hospital.messages.entity.Messages;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: im_messages
 * @Author: zeroy-cloud
 * @Date:   2022-03-25
 * @Version: V1.0
 */
public interface IMessagesService extends IService<Messages> {

	/**
	 * 获取问诊记录的回复条数
	 * @param uid	用户ID
	 * @param iid	问诊ID
	 * @return
	 */
	public int getMsgCountByiidAndUser(String uid, String iid);
}
