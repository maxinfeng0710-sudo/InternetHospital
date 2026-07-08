package com.zeroy.huamei.hospital.hhzk.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.hhzk.entity.HhzkRelease;
import com.zeroy.huamei.hospital.hhzk.mapper.HhzkReleaseMapper;
import com.zeroy.huamei.hospital.hhzk.service.HhzkReleaseService;
import com.zeroy.huamei.hospital.hhzk.service.HhzkUserService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Author MXF
 * @Email **********@**
 * @since 2023/7/17
 */
@Service
@DS("hmService")
public class HhzkReleaseServiceImpl extends ServiceImpl<HhzkReleaseMapper, HhzkRelease> implements HhzkReleaseService {
    @Override
    public boolean isuploadRelease(HhzkRelease hhzkRelease) {
        int insert = baseMapper.insert(hhzkRelease);
        if (insert==0){
            return false;
        }else {
            return true;
        }
    }

    @Override
    public HhzkRelease getReleaseByUserId(String id) {
        HhzkRelease hhzkRelease = baseMapper.selectById(id);
        return hhzkRelease;
    }

}
