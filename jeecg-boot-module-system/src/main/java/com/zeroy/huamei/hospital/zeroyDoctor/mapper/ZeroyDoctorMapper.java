package com.zeroy.huamei.hospital.zeroyDoctor.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.ZeroyDoctor;
import com.zeroy.huamei.hospital.zeroyDoctor.query.ZeroyDoctorListQuery;
import com.zeroy.huamei.hospital.zeroyDoctor.vo.ZeroyDoctorListExcelVO;
import com.zeroy.huamei.hospital.zeroyDoctor.vo.ZeroyDoctorListVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: 医生信息
 * @Author: zeroy-cloud
 * @Date:   2021-07-04
 * @Version: V1.0
 */
public interface ZeroyDoctorMapper extends BaseMapper<ZeroyDoctor> {

	List<ZeroyDoctorListVO> findListByNewPage(IPage<ZeroyDoctorListVO> page,
											  @Param("query") ZeroyDoctorListQuery query);

	List<ZeroyDoctorListExcelVO> queryPageListExportXls(IPage<ZeroyDoctorListExcelVO> page,
														@Param("query") ZeroyDoctorListQuery query);


	List<ZeroyDoctorListVO> doctorEnrollDetail(@Param("query") ZeroyDoctorListQuery query);

}
