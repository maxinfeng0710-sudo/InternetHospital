package com.zeroy.huamei.hospital.jiuzt.express.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.jiuzt.express.entity.JiuztExpressStatus;

/**
 * @author lty
 */
public interface IJiuztExpressStatusService extends IService<JiuztExpressStatus> {
    JiuztExpressStatus getByExpressId(Long expressId);
}
