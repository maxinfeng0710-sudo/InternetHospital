package com.zeroy.huamei.hospital.zeroyTelephoneMaintenance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.zeroyTelephoneMaintenance.entity.TelephoneMaintenance;

/**
 * @Description: 电话维护
 * @Author: zeroy-cloud
 * @Date:   2024-04-11
 * @Version: V1.0
 */
public interface ITelephoneMaintenanceService extends IService<TelephoneMaintenance> {
    void sendToCustomerService(String msg, String type);

    void notice(String type);
}
