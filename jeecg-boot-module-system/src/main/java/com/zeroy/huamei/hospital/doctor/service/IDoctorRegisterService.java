package com.zeroy.huamei.hospital.doctor.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.doctor.dto.DoctorBaseDTO;
import com.zeroy.huamei.hospital.doctor.dto.DoctorLicenseDTO;
import com.zeroy.huamei.hospital.doctor.entity.DoctorRegister;
import com.zeroy.huamei.hospital.doctor.vo.DoctorRegisterPageVO;
import com.zeroy.huamei.hospital.doctor.vo.DoctorRegisterVO;

public interface IDoctorRegisterService extends IService<DoctorRegister> {

    boolean saveBase(DoctorBaseDTO doctor);

    boolean saveLicense(DoctorLicenseDTO doctor);

    DoctorRegisterVO getByOpenId(String openId);

    IPage<DoctorRegisterPageVO> queryPageList(Page<DoctorRegisterPageVO> page);

    DoctorRegisterPageVO queryEnroll(String telephone);
}
