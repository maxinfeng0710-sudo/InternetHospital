package com.zeroy.huamei.hospital.medicalRecord.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.medicalRecord.dto.JdDataOverviewDTO;
import com.zeroy.huamei.hospital.medicalRecord.entity.MedicalRecord;
import com.zeroy.huamei.hospital.medicalRecord.query.MedicalRecordQuery;
import com.zeroy.huamei.hospital.medicalRecord.req.MedicalDoctorReq;
import com.zeroy.huamei.hospital.medicalRecord.req.MedicalQueryReq;
import com.zeroy.huamei.hospital.medicalRecord.vo.MedicalRecordDoctorVO;
import com.zeroy.huamei.hospital.medicalRecord.vo.MedicalRecordListAllVO;
import org.jeecg.common.api.vo.Result;

import java.text.ParseException;
import java.util.List;
import java.util.Map;

/**
 * @Description: 门诊病例
 * @Author: zeroy-cloud
 * @Date:   2021-07-15
 * @Version: V1.0
 */
public interface IMedicalRecordService extends IService<MedicalRecord> {


	IPage<MedicalRecord>  newPage(Page<MedicalRecord> page, QueryWrapper<MedicalRecord> queryWrapper);

    MedicalRecord getByInterrogationId(Long interrogationId);

    MedicalRecord getMedicalFileId(Long interrogationId) throws Exception;

    List<MedicalRecord> getByFamilyId(Long familyfilesId);

    String getJdMedicalFileId(String interrogationId) throws Exception;

    String getTyMedicalFileId(String interrogationId) throws Exception;

    Result<?> getJDFYMedicalFileId(String interrogationId) throws Exception;

    IPage<MedicalRecordListAllVO> jdListAll(MedicalRecordQuery query, Integer pageNo,Integer pageSize) throws ParseException;


    List<MedicalRecordListAllVO> jdListAllExport(MedicalRecordQuery query) throws ParseException;


    JdDataOverviewDTO jdDataOverview(MedicalQueryReq medicalQueryReq) throws ParseException;

    Map<String, Object> jdDataChart(Integer type);

    Page<MedicalRecordDoctorVO> jdDoctorData(MedicalDoctorReq req,
                                             Integer pageNo,
                                             Integer pageSize) throws ParseException;
    List<MedicalRecordDoctorVO> jdDoctorDataExport(MedicalDoctorReq req,
                                             Integer pageNo,
                                             Integer pageSize) throws ParseException;
}
