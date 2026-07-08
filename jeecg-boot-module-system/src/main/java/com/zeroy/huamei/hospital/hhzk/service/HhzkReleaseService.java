package com.zeroy.huamei.hospital.hhzk.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.hhzk.entity.HhzkRelease;

import java.util.List;

/**
 * @Author MXF
 * @Email **********@**
 * @since 2023/7/17
 */
public interface HhzkReleaseService extends IService<HhzkRelease> {

    boolean isuploadRelease(HhzkRelease hhzkRelease);

    HhzkRelease getReleaseByUserId(String id);

}
