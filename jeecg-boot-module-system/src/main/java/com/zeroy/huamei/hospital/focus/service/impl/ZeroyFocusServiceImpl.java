package com.zeroy.huamei.hospital.focus.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zeroy.huamei.hospital.focus.entity.ZeroyFocus;
import com.zeroy.huamei.hospital.focus.mapper.ZeroyFocusMapper;
import com.zeroy.huamei.hospital.focus.service.IZeroyFocusService;
import org.springframework.stereotype.Service;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.List;

/**
 * @Description: 用户关注
 * @Author: zeroy-cloud
 * @Date: 2022-04-12
 * @Version: V1.0
 */
@Service
@DS("hmService")
public class ZeroyFocusServiceImpl extends ServiceImpl<ZeroyFocusMapper, ZeroyFocus> implements IZeroyFocusService {

    @Override
    public List<ZeroyFocus> getByPersonId(Long pid) {
        return this.list(new LambdaQueryWrapper<ZeroyFocus>().eq(ZeroyFocus::getPersonHealthId, pid));
    }
}
