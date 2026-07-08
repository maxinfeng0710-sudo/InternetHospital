package com.zeroy.huamei.hospital.address.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.address.entity.PersonAddressTmp;
import com.zeroy.huamei.hospital.address.mapper.PersonAddressTmpMapper;
import com.zeroy.huamei.hospital.address.service.IPersonAddressTmpService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@DS("hmService")
@RequiredArgsConstructor
@Slf4j
public class PersonAddressTmpServiceImpl extends ServiceImpl<PersonAddressTmpMapper, PersonAddressTmp> implements IPersonAddressTmpService {

    @Override
    public Integer add(PersonAddressTmp address) {
        PersonAddressTmp old = this.getOne(
                new LambdaQueryWrapper<PersonAddressTmp>()
                        .eq(PersonAddressTmp::getLat, address.getLat())
                        .eq(PersonAddressTmp::getLng, address.getLng())
        );
        if (old != null) {
            return old.getId();
        }
        this.save(address);
        return address.getId();
    }
}
