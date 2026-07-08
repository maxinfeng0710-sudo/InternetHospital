package com.zeroy.huamei.hospital.zeroyHospital.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.inter.service.HealthCommissionBaseService;
import com.zeroy.huamei.hospital.zeroyHospital.entity.ZeroyHospital;
import com.zeroy.huamei.hospital.zeroyHospital.service.IZeroyHospitalService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.encryption.AesEncryptUtil;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

 /**
 * @Description: 医院机构表
 * @Author: zeroy-cloud
 * @Date:   2021-07-02
 * @Version: V1.0
 */
@Api(tags="医院机构表")
@RestController
@RequestMapping("/zeroyHospital/zeroyHospital")
@Slf4j
@RequiredArgsConstructor
public class ZeroyHospitalController{

	private final IZeroyHospitalService ZeroyHospitalService;
	private final HealthCommissionBaseService healthCommissionBaseService;

	/**
	 * 分页列表查询
	 *
	 * @param zeroyHospital
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "医院机构表-分页列表查询")
	@ApiOperation(value="医院机构表-分页列表查询", notes="医院机构表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(ZeroyHospital zeroyHospital,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
//		QueryWrapper<ZeroyHospital> queryWrapper = QueryGenerator.initQueryWrapper(zeroyHospital, req.getParameterMap());
		QueryWrapper<ZeroyHospital> queryWrapper = new QueryWrapper<>();
		Page<ZeroyHospital> page = new Page<>(pageNo, pageSize);
		IPage<ZeroyHospital> pageList = ZeroyHospitalService.page(page, queryWrapper);
		for (ZeroyHospital record : pageList.getRecords()) {
			record.setTelephone(AesEncryptUtil.desEncrypt(record.getTelephone()));
		}
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param zeroyHospital
	 * @return
	 */
	@AutoLog(value = "医院机构表-添加")
	@ApiOperation(value="医院机构表-添加", notes="医院机构表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody ZeroyHospital zeroyHospital) {
		zeroyHospital.setTelephone(AesEncryptUtil.encrypt(zeroyHospital.getTelephone()));
		ZeroyHospitalService.save(zeroyHospital);
		if (zeroyHospital.getIsInternetHospital()) {
			healthCommissionBaseService.uploadUnitIndicators(zeroyHospital);
		}
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param zeroyHospital
	 * @return
	 */
	@AutoLog(value = "医院机构表-编辑")
	@ApiOperation(value="医院机构表-编辑", notes="医院机构表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody ZeroyHospital zeroyHospital) {
		zeroyHospital.setTelephone(AesEncryptUtil.encrypt(zeroyHospital.getTelephone()));
		ZeroyHospitalService.updateById(zeroyHospital);
		if (zeroyHospital.getIsInternetHospital()) {
			healthCommissionBaseService.uploadUnitIndicators(zeroyHospital);
		}
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "医院机构表-通过id删除")
	@ApiOperation(value="医院机构表-通过id删除", notes="医院机构表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		ZeroyHospitalService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "医院机构表-通过id查询")
	@ApiOperation(value="医院机构表-通过id查询", notes="医院机构表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		ZeroyHospital zeroyHospital = ZeroyHospitalService.getById(id);
		if(zeroyHospital==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(zeroyHospital);
	}
}
