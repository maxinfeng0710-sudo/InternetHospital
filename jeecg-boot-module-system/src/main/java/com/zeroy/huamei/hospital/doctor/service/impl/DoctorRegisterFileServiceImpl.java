package com.zeroy.huamei.hospital.doctor.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.common.ZosUtil;
import com.zeroy.huamei.common.huaweiyun.bos.template.HuaweiyunBOSTemplate;
import com.zeroy.huamei.hospital.doctor.dto.DoctorLicenseDTO;
import com.zeroy.huamei.hospital.doctor.dto.DoctorRegisterFileDTO;
import com.zeroy.huamei.hospital.doctor.entity.DoctorRegisterFile;
import com.zeroy.huamei.hospital.doctor.mapper.DoctorRegisterFileMapper;
import com.zeroy.huamei.hospital.doctor.service.IDoctorRegisterFileService;
import com.zeroy.huamei.hospital.doctor.vo.DoctorRegisterFileVO;
import com.zeroy.huamei.hospital.doctor.vo.DoctorRegisterPageVO;
import com.zeroy.huamei.hospital.doctor.vo.DoctorRegisterVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.util.CommonUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;


@Service
@DS("hmService")
@RequiredArgsConstructor
@Slf4j
public class DoctorRegisterFileServiceImpl extends ServiceImpl<DoctorRegisterFileMapper, DoctorRegisterFile> implements IDoctorRegisterFileService {


    @Autowired
    private HuaweiyunBOSTemplate huaweiyunBOSTemplate;


    @Override
    public Long upload(MultipartFile file) {
        String filePath = huaweiyunBOSTemplate.huaweixunbos(file);
        if (filePath == null) {
            return null;
        }
        DoctorRegisterFile registerFile = new DoctorRegisterFile(filePath);
        this.save(registerFile);
        return registerFile.getId();
    }

    @Override
    public void updateLicensePhotos(DoctorLicenseDTO doctor, Long id) {
        this.update(new LambdaUpdateWrapper<DoctorRegisterFile>()
                .eq(DoctorRegisterFile::getRegisterId, id)
                .ne(DoctorRegisterFile::getFileType, DoctorRegisterFile.FILE_TYPE_AVATAR)
                .set(DoctorRegisterFile::getIsEnabled, false)
        );

        this.update(new LambdaUpdateWrapper<DoctorRegisterFile>()
                .eq(DoctorRegisterFile::getId, doctor.getIdCardBack().getId())
                .set(DoctorRegisterFile::getRegisterId, id)
                .set(DoctorRegisterFile::getFileType, DoctorRegisterFile.FILE_TYPE_ID_BACK)
                .set(DoctorRegisterFile::getIsEnabled, true)
        );

        this.update(new LambdaUpdateWrapper<DoctorRegisterFile>()
                .eq(DoctorRegisterFile::getId, doctor.getIdCardFront().getId())
                .set(DoctorRegisterFile::getRegisterId, id)
                .set(DoctorRegisterFile::getFileType, DoctorRegisterFile.FILE_TYPE_ID_FRONT)
                .set(DoctorRegisterFile::getIsEnabled, true)
        );

        this.update(new LambdaUpdateWrapper<DoctorRegisterFile>()
                .in(DoctorRegisterFile::getId, doctor.getProfessionalCertificate().stream().map(DoctorRegisterFileDTO::getId).collect(Collectors.toList()))
                .set(DoctorRegisterFile::getRegisterId, id)
                .set(DoctorRegisterFile::getFileType, DoctorRegisterFile.FILE_TYPE_PROFESSIONAL)
                .set(DoctorRegisterFile::getIsEnabled, true)
        );

        this.update(new LambdaUpdateWrapper<DoctorRegisterFile>()
                .in(DoctorRegisterFile::getId, doctor.getQualificationCertificate().stream().map(DoctorRegisterFileDTO::getId).collect(Collectors.toList()))
                .set(DoctorRegisterFile::getRegisterId, id)
                .set(DoctorRegisterFile::getFileType, DoctorRegisterFile.FILE_TYPE_QUALIFICATION)
                .set(DoctorRegisterFile::getIsEnabled, true)
        );

        this.update(new LambdaUpdateWrapper<DoctorRegisterFile>()
                .in(DoctorRegisterFile::getId, doctor.getTitleCertificate().stream().map(DoctorRegisterFileDTO::getId).collect(Collectors.toList()))
                .set(DoctorRegisterFile::getRegisterId, id)
                .set(DoctorRegisterFile::getFileType, DoctorRegisterFile.FILE_TYPE_TITLE)
                .set(DoctorRegisterFile::getIsEnabled, true)
        );

        this.update(new LambdaUpdateWrapper<DoctorRegisterFile>()
                .in(DoctorRegisterFile::getId, doctor.getSignature().stream().map(DoctorRegisterFileDTO::getId).collect(Collectors.toList()))
                .set(DoctorRegisterFile::getRegisterId, id)
                .set(DoctorRegisterFile::getFileType, DoctorRegisterFile.FILE_TYPE_SIGNATURE)
                .set(DoctorRegisterFile::getIsEnabled, true)
        );
    }


    @Override
    public void updateLicensePhotosEnroll(DoctorRegisterPageVO doctor, Long id) {
        if(doctor == null){
            return;
        }
        this.update(new LambdaUpdateWrapper<DoctorRegisterFile>()
                .eq(DoctorRegisterFile::getRegisterId, id)
                .ne(DoctorRegisterFile::getFileType, DoctorRegisterFile.FILE_TYPE_AVATAR)
                .set(DoctorRegisterFile::getIsEnabled, false)
        );
        if(doctor.getAvatar() != null) {
            this.update(
                    new LambdaUpdateWrapper<DoctorRegisterFile>()
                            .eq(DoctorRegisterFile::getId, doctor.getAvatar().getId())
                            .set(DoctorRegisterFile::getRegisterId, id)
                            .set(DoctorRegisterFile::getFileType, DoctorRegisterFile.FILE_TYPE_AVATAR)
                            .set(DoctorRegisterFile::getIsEnabled, true)
            );
        }
        if(doctor.getIdCardBack() != null) {
            this.update(new LambdaUpdateWrapper<DoctorRegisterFile>()
                    .eq(DoctorRegisterFile::getId, doctor.getIdCardBack().getId())
                    .set(DoctorRegisterFile::getRegisterId, id)
                    .set(DoctorRegisterFile::getFileType, DoctorRegisterFile.FILE_TYPE_ID_BACK)
                    .set(DoctorRegisterFile::getIsEnabled, true)
            );
        }
        if(doctor.getIdCardFront() != null) {
            this.update(new LambdaUpdateWrapper<DoctorRegisterFile>()
                    .eq(DoctorRegisterFile::getId, doctor.getIdCardFront().getId())
                    .set(DoctorRegisterFile::getRegisterId, id)
                    .set(DoctorRegisterFile::getFileType, DoctorRegisterFile.FILE_TYPE_ID_FRONT)
                    .set(DoctorRegisterFile::getIsEnabled, true)
            );
        }
        if(doctor.getProfessionalCertificate() != null && doctor.getProfessionalCertificate().size() > 0) {
            this.update(new LambdaUpdateWrapper<DoctorRegisterFile>()
                    .in(DoctorRegisterFile::getId, doctor.getProfessionalCertificate().stream().map(DoctorRegisterFileVO::getId).collect(Collectors.toList()))
                    .set(DoctorRegisterFile::getRegisterId, id)
                    .set(DoctorRegisterFile::getFileType, DoctorRegisterFile.FILE_TYPE_PROFESSIONAL)
                    .set(DoctorRegisterFile::getIsEnabled, true)
            );
        }
        if(doctor.getQualificationCertificate() != null && doctor.getQualificationCertificate().size() > 0) {
            this.update(new LambdaUpdateWrapper<DoctorRegisterFile>()
                    .in(DoctorRegisterFile::getId, doctor.getQualificationCertificate().stream().map(DoctorRegisterFileVO::getId).collect(Collectors.toList()))
                    .set(DoctorRegisterFile::getRegisterId, id)
                    .set(DoctorRegisterFile::getFileType, DoctorRegisterFile.FILE_TYPE_QUALIFICATION)
                    .set(DoctorRegisterFile::getIsEnabled, true)
            );
        }
        if(doctor.getTitleCertificate() != null && doctor.getTitleCertificate().size() > 0) {
            this.update(new LambdaUpdateWrapper<DoctorRegisterFile>()
                    .in(DoctorRegisterFile::getId, doctor.getTitleCertificate().stream().map(DoctorRegisterFileVO::getId).collect(Collectors.toList()))
                    .set(DoctorRegisterFile::getRegisterId, id)
                    .set(DoctorRegisterFile::getFileType, DoctorRegisterFile.FILE_TYPE_TITLE)
                    .set(DoctorRegisterFile::getIsEnabled, true)
            );
        }
        if(doctor.getSignature() != null && doctor.getSignature().size() > 0) {
            this.update(new LambdaUpdateWrapper<DoctorRegisterFile>()
                    .in(DoctorRegisterFile::getId, doctor.getSignature().stream().map(DoctorRegisterFileVO::getId).collect(Collectors.toList()))
                    .set(DoctorRegisterFile::getRegisterId, id)
                    .set(DoctorRegisterFile::getFileType, DoctorRegisterFile.FILE_TYPE_SIGNATURE)
                    .set(DoctorRegisterFile::getIsEnabled, true)
            );
        }
    }

    @Override
    public void fill(DoctorRegisterVO vo) {
        List<DoctorRegisterFile> list = this.list(
                new LambdaQueryWrapper<DoctorRegisterFile>()
                        .eq(DoctorRegisterFile::getRegisterId,vo.getId())
                        .eq(DoctorRegisterFile::getIsEnabled,true)
        );
        for (DoctorRegisterFile registerFile : list) {
            if(registerFile.getFileType() == DoctorRegisterFile.FILE_TYPE_AVATAR){
                vo.setAvatar(new DoctorRegisterFileVO(registerFile));
            }
            if(registerFile.getFileType() == DoctorRegisterFile.FILE_TYPE_ID_FRONT){
                vo.setIdCardFront(new DoctorRegisterFileVO(registerFile));
            }
            if(registerFile.getFileType() == DoctorRegisterFile.FILE_TYPE_ID_BACK){
                vo.setIdCardBack(new DoctorRegisterFileVO(registerFile));
            }
            if(registerFile.getFileType() == DoctorRegisterFile.FILE_TYPE_PROFESSIONAL){
                vo.addProfessional(registerFile);
            }
            if(registerFile.getFileType() == DoctorRegisterFile.FILE_TYPE_QUALIFICATION){
                vo.addQualification(registerFile);
            }
            if(registerFile.getFileType() == DoctorRegisterFile.FILE_TYPE_TITLE){
                vo.addTitleCertificate(registerFile);
            }
            if(registerFile.getFileType() == DoctorRegisterFile.FILE_TYPE_SIGNATURE){
                vo.addSignature(registerFile);
            }
        }

    }

    @Override
    public void fill(DoctorRegisterPageVO vo) {
        if(vo == null){
            return;
        }
        List<DoctorRegisterFile> list = this.list(
                new LambdaQueryWrapper<DoctorRegisterFile>()
                        .eq(DoctorRegisterFile::getRegisterId,vo.getId())
                        .eq(DoctorRegisterFile::getIsEnabled,true)
        );
        for (DoctorRegisterFile registerFile : list) {
            if(registerFile.getFileType() == DoctorRegisterFile.FILE_TYPE_AVATAR){
                vo.setAvatar(new DoctorRegisterFileVO(registerFile));
            }
            if(registerFile.getFileType() == DoctorRegisterFile.FILE_TYPE_ID_FRONT){
                vo.setIdCardFront(new DoctorRegisterFileVO(registerFile));
            }
            if(registerFile.getFileType() == DoctorRegisterFile.FILE_TYPE_ID_BACK){
                vo.setIdCardBack(new DoctorRegisterFileVO(registerFile));
            }
            if(registerFile.getFileType() == DoctorRegisterFile.FILE_TYPE_PROFESSIONAL){
                vo.addProfessional(registerFile);
            }
            if(registerFile.getFileType() == DoctorRegisterFile.FILE_TYPE_QUALIFICATION){
                vo.addQualification(registerFile);
            }
            if(registerFile.getFileType() == DoctorRegisterFile.FILE_TYPE_TITLE){
                vo.addTitleCertificate(registerFile);
            }
            if(registerFile.getFileType() == DoctorRegisterFile.FILE_TYPE_SIGNATURE){
                vo.addSignature(registerFile);
            }
        }
    }

    @Override
    public String uploadSignImage(MultipartFile file) {
        return this.uploadLocal(file);
    }

    private String uploadLocal(MultipartFile mf) {
        return ZosUtil.upload(mf);
    }

}
