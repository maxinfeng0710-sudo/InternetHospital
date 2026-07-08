package com.zeroy.huamei.hospital.zeroyTelephoneMaintenance.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.common.ChuanglanUtil;
import com.zeroy.huamei.common.QiMoUtil;
import lombok.extern.slf4j.Slf4j;
import com.zeroy.huamei.hospital.zeroyTelephoneMaintenance.entity.TelephoneMaintenance;
import com.zeroy.huamei.hospital.zeroyTelephoneMaintenance.mapper.TelephoneMaintenanceMapper;
import com.zeroy.huamei.hospital.zeroyTelephoneMaintenance.service.ITelephoneMaintenanceService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * @Description: 电话维护
 * @Author: zeroy-cloud
 * @Date:   2024-04-11
 * @Version: V1.0
 */
@Service
@DS("hmService")
@Slf4j
public class TelephoneMaintenanceServiceImpl extends ServiceImpl<TelephoneMaintenanceMapper, TelephoneMaintenance> implements ITelephoneMaintenanceService {

    /**
     * 内部短信通知
     */
    @Override
    public void sendToCustomerService(String msg, String type) {
        QueryWrapper<TelephoneMaintenance> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("statue", 1);
        queryWrapper.like("type",type);
        List<TelephoneMaintenance> list= this.list(queryWrapper);
        list.stream().forEach(x->{
            String txt = x.getSmsDescription();
            txt = StringUtils.isEmpty(x.getSmsDescription()) ? msg : txt.replace(":TXT", msg);
            String mobiles = x.getMobile();
            String[] mobile = mobiles.split(",");
            for(String call : mobile){
                if (x.getNoticeType() == null || x.getNoticeType() == TelephoneMaintenance.NOTICE_TYPE_MSG) {
                    ChuanglanUtil.sendSMSByPhone(txt, call);
                } else if (x.getNoticeType() == TelephoneMaintenance.NOTICE_TYPE_PHONE) {
                    if (x.needCall()) {
                        QiMoUtil.call(call, txt);
                    }
                }
            }
        });
    }

    @Override
    public void notice(String type) {
        List<TelephoneMaintenance> list= this.list(
                new LambdaQueryWrapper<TelephoneMaintenance>()
                        .eq(TelephoneMaintenance::getStatue, 1)
                        .like(TelephoneMaintenance::getType, type)
        );
        for (TelephoneMaintenance telephoneMaintenance : list) {
                String txt = telephoneMaintenance.getSmsDescription().replace(":TXT", "");
                String[] mobiles = telephoneMaintenance.getMobile().split(",");
                for(String number : mobiles){
                    if (telephoneMaintenance.getNoticeType() == null || telephoneMaintenance.getNoticeType() == TelephoneMaintenance.NOTICE_TYPE_MSG) {
                        ChuanglanUtil.sendSMSByPhone(txt, number);
                    } else if (telephoneMaintenance.getNoticeType() == TelephoneMaintenance.NOTICE_TYPE_PHONE) {
                        if (telephoneMaintenance.needCall()) {
                            QiMoUtil.call(number, txt);
                        }
                    }
            }
        }
    }
}
