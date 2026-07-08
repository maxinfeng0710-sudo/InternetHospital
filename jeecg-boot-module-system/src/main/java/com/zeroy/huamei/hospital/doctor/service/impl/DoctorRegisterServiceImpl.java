package com.zeroy.huamei.hospital.doctor.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.doctor.dto.DoctorBaseDTO;
import com.zeroy.huamei.hospital.doctor.dto.DoctorLicenseDTO;
import com.zeroy.huamei.hospital.doctor.entity.DoctorRegister;
import com.zeroy.huamei.hospital.doctor.entity.DoctorRegisterFile;
import com.zeroy.huamei.hospital.doctor.mapper.DoctorRegisterMapper;
import com.zeroy.huamei.hospital.doctor.service.IDoctorRegisterFileService;
import com.zeroy.huamei.hospital.doctor.service.IDoctorRegisterService;
import com.zeroy.huamei.hospital.doctor.vo.DoctorRegisterPageVO;
import com.zeroy.huamei.hospital.doctor.vo.DoctorRegisterVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.util.encryption.AesEncryptUtil;
import org.springframework.stereotype.Service;


@Service
@DS("hmService")
@RequiredArgsConstructor
@Slf4j
public class DoctorRegisterServiceImpl extends ServiceImpl<DoctorRegisterMapper, DoctorRegister> implements IDoctorRegisterService {

    private final IDoctorRegisterFileService registerFileService;

    @Override
    public boolean saveBase(DoctorBaseDTO doctor) {
        DoctorRegister old = this.getBaseMapper().getByOpenId(doctor.getOpenId());
        DoctorRegister doctorRegister;
        if (old == null) {
            doctorRegister = new DoctorRegister(doctor);
            this.save(doctorRegister);
        } else {
            doctorRegister = old.updateInfo(doctor);
            this.updateById(doctorRegister);
        }
        registerFileService.update(
                new LambdaUpdateWrapper<DoctorRegisterFile>()
                        .eq(DoctorRegisterFile::getRegisterId, doctorRegister.getId())
                        .eq(DoctorRegisterFile::getFileType, DoctorRegisterFile.FILE_TYPE_AVATAR)
                        .set(DoctorRegisterFile::getIsEnabled, false)
        );

        registerFileService.update(
                new LambdaUpdateWrapper<DoctorRegisterFile>()
                        .eq(DoctorRegisterFile::getId, doctor.getAvatar().getId())
                        .set(DoctorRegisterFile::getRegisterId, doctorRegister.getId())
                        .set(DoctorRegisterFile::getFileType, DoctorRegisterFile.FILE_TYPE_AVATAR)
                        .set(DoctorRegisterFile::getIsEnabled, true)
        );
        return true;
    }

    @Override
    public boolean saveLicense(DoctorLicenseDTO doctor) {
        DoctorRegister old = this.getBaseMapper().getByOpenId(doctor.getOpenId());
        if (old == null) {
            return false;
        }
        DoctorRegister doctorRegister = old.updateInfo(doctor);
        this.updateById(doctorRegister);
        registerFileService.updateLicensePhotos(doctor, doctorRegister.getId());
        return true;
    }

    @Override
    public DoctorRegisterVO getByOpenId(String openId) {
        DoctorRegister old = this.getBaseMapper().getByOpenId(openId);
        if (old == null) {
            return null;
        }
        DoctorRegisterVO vo = new DoctorRegisterVO(old);
        registerFileService.fill(vo);
        return vo;
    }

    @Override
    public IPage<DoctorRegisterPageVO> queryPageList(Page<DoctorRegisterPageVO> page) {
        IPage<DoctorRegisterPageVO> result = this.getBaseMapper().queryPageList(page);
        for (DoctorRegisterPageVO record : result.getRecords()) {
            if(StringUtils.isNoneBlank(record.getPhone())) {
                record.setPhone(AesEncryptUtil.encrypt(record.getPhone()));
            }
            if(StringUtils.isNoneBlank(record.getIdCardNumber())) {
                record.setIdCardNumber(AesEncryptUtil.encrypt(record.getIdCardNumber()));
            }
            registerFileService.fill(record);
        }
        return result;
    }

    @Override
    public DoctorRegisterPageVO queryEnroll(String telephone) {
        DoctorRegisterPageVO result = this.getBaseMapper().queryEnroll(telephone);
        registerFileService.fill(result);
        return result;
    }
}
