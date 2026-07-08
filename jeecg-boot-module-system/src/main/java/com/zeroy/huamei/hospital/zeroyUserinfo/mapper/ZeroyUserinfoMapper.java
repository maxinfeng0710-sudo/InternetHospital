package com.zeroy.huamei.hospital.zeroyUserinfo.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.ZeroyUserinfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: 医生账户
 * @Author: zeroy-cloud
 * @Date:   2021-07-04
 * @Version: V1.0
 */
public interface ZeroyUserinfoMapper extends BaseMapper<ZeroyUserinfo> {

	List<ZeroyUserinfo> findListByNewPage(@Param("page") IPage<ZeroyUserinfo> page,
            @Param(Constants.WRAPPER) Wrapper<ZeroyUserinfo> wrapper);

	ZeroyUserinfo selectByDoctorId(@Param("hisId") String hisId);


	List<ZeroyUserinfo> selectByDoctorPaiDanId();

	List<ZeroyUserinfo> selectByDoctorPaiDanIdXianXia();

	List<ZeroyUserinfo> selectByDoctorPaiDanIdNoXianXia();

	List<ZeroyUserinfo> selectByDoctorPaiDanIdNo();

	List<ZeroyUserinfo> zeroyUserinfoList();
}
