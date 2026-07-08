package com.zeroy.huamei.hospital.zeroyUserinfo.service;

import com.zeroy.huamei.hospital.zeroyDoctor.vo.ZeroyDoctorListVO;
import com.zeroy.huamei.hospital.zeroyUserinfo.bo.ZeroyUserinfoBO;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.ZeroyUserinfo;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.zeroyUserinfo.req.DoctorBatchEditReq;
import org.jeecg.common.api.vo.Result;

import java.util.List;

/**
 * @Description: 医生账户
 * @Author: zeroy-cloud
 * @Date:   2021-07-04
 * @Version: V1.0
 */
public interface IZeroyUserinfoService extends IService<ZeroyUserinfo> {

	/**
	 * 获取当前用户对应的账号信息
	 * @return
	 * @throws Exception
	 */
	ZeroyUserinfoBO getUserInfoBySystemId() throws Exception;
	
	IPage<ZeroyUserinfo>  newPage(Page<ZeroyUserinfo> page, QueryWrapper<ZeroyUserinfo> queryWrapper);

	ZeroyUserinfo getUserInfoByDoctorId(Long doctorId);

	ZeroyUserinfo getByTelephone(String doctorPhone);

	ZeroyUserinfo getByUserAccount(String phone);

	boolean add(ZeroyUserinfo zeroyUserinfo) throws Exception;

	void edit(ZeroyUserinfo zeroyUserinfo) throws Exception;

	List<ZeroyUserinfo> zeroyUserinfos ();

	boolean addEnroll(ZeroyDoctorListVO doctor) throws Exception;

	Result<?> batchEditDoctors(DoctorBatchEditReq doctor) throws Exception;


	String addEnrollExportXls(ZeroyDoctorListVO doctor) throws Exception;
}
