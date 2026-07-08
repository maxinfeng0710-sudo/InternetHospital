package com.zeroy.huamei.hospital.address.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.address.entity.PersonAddress;
import com.zeroy.huamei.hospital.address.mapper.PersonAddressMapper;
import com.zeroy.huamei.hospital.address.service.IPersonAddressService;
import com.zeroy.huamei.hospital.person.entity.Person;
import com.zeroy.huamei.hospital.person.service.IPersonService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@DS("hmService")
@RequiredArgsConstructor
@Slf4j
public class PersonAddressServiceImpl extends ServiceImpl<PersonAddressMapper, PersonAddress> implements IPersonAddressService {

    private final IPersonService personService;

    @Override
    public List<PersonAddress> listByWeChatId(String wechatId) {
        Person person = personService.getByOpenId(wechatId);
        return this.list(
                new LambdaQueryWrapper<PersonAddress>()
                        .eq(PersonAddress::getPersonId, person.getId())
                        .eq(PersonAddress::getIsEnabled, true)
                        .orderByDesc(PersonAddress::getCreateTime)
        );
    }

    @Override
    public boolean save(PersonAddress apply, String wechatId) {
        Person person = personService.getByOpenId(wechatId);
        apply.setPersonId(person.getId());
        apply.setIsEnabled(true);
        return this.save(apply);
    }

    @Override
    public boolean saveDoctor(PersonAddress apply) {
        apply.setIsEnabled(true);
        return this.save(apply);
    }

    @Override
    public PersonAddress getDefaultAddress(Long personId) {
        return this.getOne(
                new LambdaQueryWrapper<PersonAddress>()
                        .eq(PersonAddress::getIsDefault, true)
                        .eq(PersonAddress::getIsEnabled, true)
                        .eq(PersonAddress::getPersonId, personId),
                false
        );
    }
}
