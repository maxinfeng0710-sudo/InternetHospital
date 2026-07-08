package com.zeroy.huamei.hospital.person.service;

import com.zeroy.huamei.hospital.person.entity.Person;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: 患者信息
 * @Author: zeroy-cloud
 * @Date:   2021-07-13
 * @Version: V1.0
 */
public interface IPersonService extends IService<Person> {

    Person getByPhone(String phone);

    Person getByOpenId(String openId);

    List<Person> getByOpenIdList(String openId);
}
