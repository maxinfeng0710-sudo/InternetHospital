package com.zeroy.huamei.hospital.focus.service;

import com.zeroy.huamei.hospital.focus.entity.ZeroyFocus;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @Description: 用户关注
 * @Author: zeroy-cloud
 * @Date:   2022-04-12
 * @Version: V1.0
 */
public interface IZeroyFocusService extends IService<ZeroyFocus> {

    List<ZeroyFocus> getByPersonId(Long pid);
}
