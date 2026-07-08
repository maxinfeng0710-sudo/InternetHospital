package com.zeroy.huamei.hospital.familyfiles.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.dto.InterviewDataDTO;
import com.zeroy.huamei.hospital.familyfiles.dto.FamilyFilesDTO;
import com.zeroy.huamei.hospital.familyfiles.dto.FamilyfilesAddDTO;
import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import com.zeroy.huamei.hospital.familyfiles.mapper.FamilyfilesMapper;
import com.zeroy.huamei.hospital.familyfiles.service.IFamilyfilesService;
import com.zeroy.huamei.hospital.rpc.business.service.IBusinessSystemClient;
import com.zeroy.huamei.hospital.person.entity.Person;
import com.zeroy.huamei.hospital.person.service.IPersonService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.util.encryption.AesEncryptUtil;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description: 患者档案关系
 * @Author: zeroy-cloud
 * @Date: 2021-07-14
 * @Version: V1.0
 */
@Service
@Slf4j
@RequiredArgsConstructor
@DS("hmService")
public class FamilyfilesServiceImpl extends ServiceImpl<FamilyfilesMapper, Familyfiles> implements IFamilyfilesService {

    private final IBusinessSystemClient businessSystemClient;
    private final IPersonService personService;

    @Override
    public Familyfiles addFamily(FamilyfilesAddDTO info, String wechatId) {

        Person p = personService.getByOpenId(wechatId);
        Familyfiles familyfiles = new Familyfiles(info);

        if (info.getIsFromBusiness() != null && info.getIsFromBusiness()) {
            FamilyFilesDTO dto = new FamilyFilesDTO(info, p.getTelephone());
            String businessPatientId = businessSystemClient.addPatient(dto);
            familyfiles.setBusinessPatientId(businessPatientId);
        }
        familyfiles.setPersonId(p.getId());
        this.saveOrUpdate(familyfiles);
        return familyfiles;
    }

    @Override
    public Familyfiles addJDFamily(InterviewDataDTO info) {
        List<Person> personList = personService.getByOpenIdList(AesEncryptUtil.encrypt("JDWZ" + info.getTelephoneDesEncrypt()));
        Person p = personList.get(0);
        Familyfiles familyfiles = new Familyfiles(info);
        familyfiles.setPersonId(p.getId());
        this.saveOrUpdate(familyfiles);
        return familyfiles;
    }

    @Override
    public Familyfiles addYLFamily(InterviewDataDTO info) {
        Person p = personService.getByOpenId(AesEncryptUtil.encrypt("YL" + info.getTelephoneDesEncrypt()));
        Familyfiles familyfiles = new Familyfiles(info);
        familyfiles.setPersonId(p.getId());
        this.saveOrUpdate(familyfiles);
        return familyfiles;
    }
}
