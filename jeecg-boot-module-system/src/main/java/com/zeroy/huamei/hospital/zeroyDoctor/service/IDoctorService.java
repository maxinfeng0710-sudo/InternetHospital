package com.zeroy.huamei.hospital.zeroyDoctor.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.ZeroyDoctor;
import com.zeroy.huamei.hospital.zeroyDoctor.query.ZeroyDoctorListQuery;
import com.zeroy.huamei.hospital.zeroyDoctor.vo.ZeroyDoctorListExcelVO;
import com.zeroy.huamei.hospital.zeroyDoctor.vo.ZeroyDoctorListVO;

import java.util.List;

/**
 * @Description: 医生信息
 * @Author: zeroy-cloud
 * @Date:   2021-07-04
 * @Version: V1.0
 */
public interface IDoctorService extends IService<ZeroyDoctor> {
	IPage<ZeroyDoctorListVO>  queryPageList(Page<ZeroyDoctorListVO> page, ZeroyDoctorListQuery query);

	List<ZeroyDoctor> listOnlineGpDoctors(String channel);

    ZeroyDoctor getByUserId(Long userId);

    ZeroyDoctor getByPhone(String phone);

    List<ZeroyDoctorListVO>  doctorEnrollDetail(ZeroyDoctorListQuery query);

    IPage<ZeroyDoctorListExcelVO>  queryPageListExportXls(Page<ZeroyDoctorListExcelVO> page, ZeroyDoctorListQuery query);

    List<ZeroyDoctorListExcelVO>  doctorEnrollExportXls(List<ZeroyDoctorListExcelVO> list);
}
