package com.zeroy.huamei.hospital.person.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zeroy.huamei.hospital.person.entity.Person;
import com.zeroy.huamei.hospital.person.mapper.PersonMapper;
import com.zeroy.huamei.hospital.person.service.IPersonService;
import org.springframework.stereotype.Service;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.List;

/**
 * @Description: 患者信息
 * @Author: zeroy-cloud
 * @Date: 2021-07-13
 * @Version: V1.0
 */
@Service
@DS("hmService")
public class PersonServiceImpl extends ServiceImpl<PersonMapper, Person> implements IPersonService {

    @Override
    public Person getByPhone(String phone) {
        return this.getOne(new LambdaQueryWrapper<Person>().eq(Person::getTelephone, phone));
    }

    @Override
    public Person getByOpenId(String openId) {
        return this.getOne(new LambdaQueryWrapper<Person>().eq(Person::getWechatId, openId));
    }

    @Override
    public List<Person> getByOpenIdList(String openId) {
        return this.list(new LambdaQueryWrapper<Person>().eq(Person::getWechatId, openId));
    }
}
