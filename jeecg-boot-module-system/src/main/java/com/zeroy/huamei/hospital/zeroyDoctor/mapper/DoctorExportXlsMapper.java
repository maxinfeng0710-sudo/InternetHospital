package com.zeroy.huamei.hospital.zeroyDoctor.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.DoctorExportXls;
import com.zeroy.huamei.hospital.zeroyDoctor.vo.DoctorExportXlsVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;


public interface DoctorExportXlsMapper extends BaseMapper<DoctorExportXls> {

    List<DoctorExportXlsVO> doctorExportXlsList(@Param("page") Page<DoctorExportXlsVO> page);
}
