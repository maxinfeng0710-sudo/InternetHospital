package com.zeroy.huamei.hospital.medicalRecord.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.zeroy.huamei.hospital.medicalRecord.entity.MedicalRecord;
import com.zeroy.huamei.hospital.medicalRecord.query.MedicalRecordQuery;
import com.zeroy.huamei.hospital.medicalRecord.req.MedicalQueryReq;
import com.zeroy.huamei.hospital.medicalRecord.vo.MedicalRecordDoctorVO;
import com.zeroy.huamei.hospital.medicalRecord.vo.MedicalRecordListAllVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * @Description: 门诊病例
 * @Author: zeroy-cloud
 * @Date:   2021-07-15
 * @Version: V1.0
 */
public interface MedicalRecordMapper extends BaseMapper<MedicalRecord> {

	List<MedicalRecord> findListByNewPage(@Param("page") IPage<MedicalRecord> page,
										  @Param(Constants.WRAPPER) Wrapper<MedicalRecord> wrapper);

	List<MedicalRecordListAllVO> jdListAll(@Param("pageNo") Integer pageNo,
										   @Param("pageSize") Integer pageSize,
										 @Param("query") MedicalRecordQuery query);

	Integer jdListAllCount(@Param("query") MedicalRecordQuery query);

	List<MedicalRecordListAllVO> jdListAllExport(@Param("query") MedicalRecordQuery query);

	List<MedicalRecordListAllVO> jdDataOverview(@Param("query") MedicalQueryReq medicalQueryReq);

	List<Map<String, Object>> jdDataChart(@Param("type") Integer type);

	List<MedicalRecordDoctorVO> jdDoctorData(@Param("pageNo") Integer pageNo,
											 @Param("pageSize") Integer pageSize);
	List<MedicalRecordDoctorVO> jdDoctorDataExportXls();
	Integer jdDoctorDataCount();
}
