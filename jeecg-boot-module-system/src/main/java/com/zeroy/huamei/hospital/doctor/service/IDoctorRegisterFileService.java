package com.zeroy.huamei.hospital.doctor.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.doctor.dto.DoctorLicenseDTO;
import com.zeroy.huamei.hospital.doctor.entity.DoctorRegisterFile;
import com.zeroy.huamei.hospital.doctor.vo.DoctorRegisterPageVO;
import com.zeroy.huamei.hospital.doctor.vo.DoctorRegisterVO;
import com.zeroy.huamei.hospital.zeroyDoctor.vo.ZeroyDoctorListVO;
import org.springframework.web.multipart.MultipartFile;

public interface IDoctorRegisterFileService extends IService<DoctorRegisterFile> {
    Long upload(MultipartFile file);

    void updateLicensePhotos(DoctorLicenseDTO doctor, Long id);

    void fill(DoctorRegisterVO vo);

    void fill(DoctorRegisterPageVO vo);

    String uploadSignImage(MultipartFile file);

    void updateLicensePhotosEnroll(DoctorRegisterPageVO doctor, Long id);
}
