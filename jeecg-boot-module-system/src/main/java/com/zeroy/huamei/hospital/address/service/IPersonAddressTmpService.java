package com.zeroy.huamei.hospital.address.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.address.entity.PersonAddressTmp;

public interface IPersonAddressTmpService extends IService<PersonAddressTmp> {
    Integer add(PersonAddressTmp address);
}
