package com.zeroy.huamei.hospital.zeroyDoctor.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.DoctorExportXls;
import com.zeroy.huamei.hospital.zeroyDoctor.vo.DoctorExportXlsVO;

import java.util.List;

public interface DoctorExportXlsService extends IService<DoctorExportXls> {

    IPage<DoctorExportXlsVO> doctorExportXlsList(Page<DoctorExportXlsVO> page);


    void triggerEnroll(List<DoctorExportXls> pageList);
}
