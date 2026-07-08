package com.zeroy.huamei.hospital.zeroyDoctor.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.RDoctorChannel;
import com.zeroy.huamei.hospital.zeroyDoctor.mapper.RDoctorChannelMapper;
import com.zeroy.huamei.hospital.zeroyDoctor.service.IRDoctorChannelService;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.ZeroyUserinfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@DS("hmService")
@RequiredArgsConstructor
public class RDoctorChannelServiceImpl extends ServiceImpl<RDoctorChannelMapper, RDoctorChannel> implements IRDoctorChannelService {

    @Override
    public List<RDoctorChannel> listByDoctorId(Long doctorId) {
        return this.list(
                new LambdaQueryWrapper<RDoctorChannel>()
                        .eq(RDoctorChannel::getDoctorId, doctorId)
        );
    }

    @Override
    public void add(ZeroyUserinfo zeroyUserinfo) {
        this.remove(
                new LambdaQueryWrapper<RDoctorChannel>()
                        .eq(RDoctorChannel::getDoctorId, zeroyUserinfo.getDoctorId())
        );
        if (zeroyUserinfo.getChannel() == null || zeroyUserinfo.getChannel().size() == 0) {
            return;
        }
        List<RDoctorChannel> list = new ArrayList<>();
        for (String s : zeroyUserinfo.getChannel()) {
            RDoctorChannel rDoctorChannel = new RDoctorChannel();
            rDoctorChannel.setDoctorId(zeroyUserinfo.getDoctorId());
            rDoctorChannel.setChannel(s);
            list.add(rDoctorChannel);
        }
        this.saveBatch(list);
    }

    @Override
    public void delete(ZeroyUserinfo zeroyUserinfo) {
        this.remove(
                new LambdaQueryWrapper<RDoctorChannel>()
                        .eq(RDoctorChannel::getDoctorId, zeroyUserinfo.getDoctorId())
                        .in(RDoctorChannel::getChannel, zeroyUserinfo.getChannel())
        );
    }
}
