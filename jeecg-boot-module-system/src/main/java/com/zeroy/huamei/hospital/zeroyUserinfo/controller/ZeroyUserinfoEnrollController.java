package com.zeroy.huamei.hospital.zeroyUserinfo.controller;

import cn.hutool.core.util.IdcardUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.zeroyDoctor.query.ZeroyDoctorListQuery;
import com.zeroy.huamei.hospital.zeroyDoctor.service.IDoctorService;
import com.zeroy.huamei.hospital.zeroyDoctor.vo.ZeroyDoctorListExcelVO;
import com.zeroy.huamei.hospital.zeroyDoctor.vo.ZeroyDoctorListVO;
import com.zeroy.huamei.hospital.zeroyUserinfo.bo.ZeroyUserinfoBO;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.ZeroyUserinfo;
import com.zeroy.huamei.hospital.zeroyUserinfo.req.DoctorBatchEditReq;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * @Description: 医生账户
 * @Author: zeroy-cloud
 * @Date:   2025-07-16
 * @Version: V1.0
 */
@Api(tags="医生账户")
@RestController
@RequestMapping("/doctorEnroll")
@Slf4j
@RequiredArgsConstructor
public class ZeroyUserinfoEnrollController extends JeecgController<ZeroyUserinfo, IZeroyUserinfoService> {

	private final IZeroyUserinfoService zeroyUserinfoService;
	@Autowired
	private IDoctorService zeroyDoctorService;

	/**
	 * 分页列表查询
	 */
	@AutoLog(value = "医生信息-分页列表查询")
	@ApiOperation(value = "医生信息-分页列表查询", notes = "医生信息-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(ZeroyDoctorListQuery query,
								   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
								   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize, HttpServletRequest req) {
		try {
			ZeroyUserinfoBO user = zeroyUserinfoService.getUserInfoBySystemId();
			if (!user.checkSystemAdmin()) {
				query.setInstitutionId(user.getInstitutionId());
			}
		} catch (Exception e) {
			log.error(e.getMessage());
			return Result.error("查询异常");
		}
		Page<ZeroyDoctorListVO> page = new Page<>(pageNo, pageSize);
		IPage<ZeroyDoctorListVO> pageList = zeroyDoctorService.queryPageList(page, query);
		return Result.OK(pageList);
	}

	/**
	 * 详情查询
	 */
	@AutoLog(value = "医生信息-详情查询")
	@ApiOperation(value = "医生信息-详情查询", notes = "医生信息-详情查询")
	@GetMapping(value = "/doctorEnrollDetail")
	public Result<?> doctorEnrollDetail(ZeroyDoctorListQuery query, HttpServletRequest req) {
		try {
			ZeroyUserinfoBO user = zeroyUserinfoService.getUserInfoBySystemId();
			if (!user.checkSystemAdmin()) {
				query.setInstitutionId(user.getInstitutionId());
			}
		} catch (Exception e) {
			log.error(e.getMessage());
			return Result.error("查询异常");
		}
		List<ZeroyDoctorListVO> list = zeroyDoctorService.doctorEnrollDetail(query);
		return Result.OK(list);
	}
	
	/**
	 * 导出excel
	 *
	 * @param query
	 * @param pageNo
	 * @param req
	 */
	@RequestMapping(value = "/exportXls")
	public ModelAndView exportXls(ZeroyDoctorListQuery query,
									 @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
									 HttpServletRequest req) {
		LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		Page<ZeroyDoctorListExcelVO> page = new Page<>(pageNo, 100000);
		IPage<ZeroyDoctorListExcelVO> pageList = zeroyDoctorService.queryPageListExportXls(page, query);
		ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
		mv.addObject(NormalExcelConstants.FILE_NAME, "医生账户");
		mv.addObject(NormalExcelConstants.CLASS, ZeroyDoctorListExcelVO.class);
		ExportParams exportParams = new ExportParams("医生账户报表", "导出人:" + sysUser.getRealname(),"医生账户");
		mv.addObject(NormalExcelConstants.PARAMS, exportParams);
		List<ZeroyDoctorListExcelVO> list = pageList.getRecords();
		list = zeroyDoctorService.doctorEnrollExportXls(list);
		mv.addObject(NormalExcelConstants.DATA_LIST, list);
		return mv;
	}

	/**
	 * 保存数据
	 *
	 * @param doctor
	 * @return
	 */
	@PostMapping(value = "/addOrUpdateEnroll")
	public Result<?> saveLicense(@RequestBody ZeroyDoctorListVO doctor) throws Exception {
		if (!IdcardUtil.isValidCard(doctor.getIdCard())) {
			return Result.error("请填写正确的身份证号！");
		}
		boolean result = zeroyUserinfoService.addEnroll(doctor);
		if(!result){
			return Result.error("添加失败");
		}
		return Result.OK("添加成功！");
	}



	/**
	 * 详情查询
	 */
	@AutoLog(value = "医生信息-详情查询")
	@ApiOperation(value = "医生信息-详情查询", notes = "医生信息-详情查询")
	@GetMapping(value = "/doctorEndEnrollDetail")
	public Result<?> doctorEndEnrollDetail(ZeroyDoctorListQuery query, HttpServletRequest req) {
		List<ZeroyDoctorListVO> list = zeroyDoctorService.doctorEnrollDetail(query);
		return Result.OK(list);
	}

	/**
	 * 保存数据
	 *
	 * @param doctor
	 * @return
	 */
	@PostMapping(value = "/addOrUpdateEndEnroll")
	public Result<?> addOrUpdateEndEnroll(@RequestBody ZeroyDoctorListVO doctor) throws Exception {
		if (!IdcardUtil.isValidCard(doctor.getIdCard())) {
			return Result.error("请填写正确的身份证号！");
		}
		doctor.setType("医生修改");
		boolean result = zeroyUserinfoService.addEnroll(doctor);
		if(!result){
			return Result.error("添加失败");
		}
		return Result.OK("添加成功！");
	}

	@PostMapping("/batchEdit")
	public Result<?> batchEditDoctors(@RequestBody DoctorBatchEditReq request) throws Exception {
		return zeroyUserinfoService.batchEditDoctors(request);
	}
}
