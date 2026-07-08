package com.zeroy.huamei.hospital.zeroyDoctor.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.RDoctorChannel;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.ZeroyUserinfo;

import java.util.List;

public interface IRDoctorChannelService extends IService<RDoctorChannel> {

    List<RDoctorChannel> listByDoctorId(Long doctorId);

    void add(ZeroyUserinfo zeroyUserinfo);

    void delete(ZeroyUserinfo zeroyUserinfo);
}
