package com.zeroy.huamei.hospital.report.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeroy.huamei.hospital.report.entity.QuoEntity;
import com.zeroy.huamei.hospital.report.entity.QuoListEntity;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface IHospitalReportMapper extends BaseMapper<QuoEntity> {

    List<QuoEntity> findListByNewPage(@Param("page") IPage<QuoEntity> page,
									  @Param("query") QuoEntity quoEntity);

    List<QuoListEntity> findListByTotalPage(@Param("hospitalId") Long hospitalId,
											@Param("beginTime") String beginTime,
											@Param("endTime") String endTime);

    List<QuoListEntity> findListByDoctorTotalPage(@Param("hospitalId") Long hospitalId,
												  @Param("beginTime") String beginTime,
												  @Param("endTime") String endTime);

    Integer getQuoAll();//问诊总数

    Integer getQuoWestScriptAll();//西药处方总数

    Integer getQuoOnlineAll();//在线问诊总数
}
