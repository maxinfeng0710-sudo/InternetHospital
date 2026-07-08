package com.zeroy.huamei.hospital.address.service;

import com.zeroy.huamei.hospital.address.entity.PersonAddress;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface IPersonAddressService extends IService<PersonAddress> {

    List<PersonAddress> listByWeChatId(String wechatId);


    boolean save(PersonAddress apply, String wechatId);

    PersonAddress getDefaultAddress(Long personId);

    boolean saveDoctor(PersonAddress apply);
}
