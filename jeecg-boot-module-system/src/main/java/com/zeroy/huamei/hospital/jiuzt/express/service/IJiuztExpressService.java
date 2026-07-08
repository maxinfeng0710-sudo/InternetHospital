package com.zeroy.huamei.hospital.jiuzt.express.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.jiuzt.express.entity.JiuztExpress;
import com.zeroy.huamei.hospital.jiuzt.express.vo.JiuztExpressStatusVO;

/**
 * @author lty
 */
public interface IJiuztExpressService extends IService<JiuztExpress> {
    IPage<JiuztExpressStatusVO> pageStatus(Page<JiuztExpressStatusVO> page, Integer status);

    boolean changeStatus(Long expressId);
}
