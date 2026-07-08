package com.zeroy.huamei.hospital.pharmacy.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.inter.service.HealthCommissionBaseService;
import com.zeroy.huamei.hospital.pharmacy.dto.PharmacyDecoctingAmountDTO;
import com.zeroy.huamei.hospital.pharmacy.entity.Pharmacy;
import com.zeroy.huamei.hospital.pharmacy.req.PharmacyReq;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyDecoctingAmountService;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyService;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacySubService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.Arrays;

/**
 * @Description: 药房管理
 * @Author: zeroy-cloud
 * @Date:   2021-07-04
 * @Version: V1.0
 */
@Api(tags="药房管理")
@RestController
@RequestMapping("/pharmacy")
@RequiredArgsConstructor
@Slf4j
public class PharmacyController extends JeecgController<Pharmacy, IPharmacyService> {
	private final IPharmacyService pharmacyService;
	private final HealthCommissionBaseService healthCommissionBaseService;
	private final IPharmacyDecoctingAmountService pharmacyDecoctingAmountService;
	private final IPharmacySubService pharmacySubService;

	/**
	 * 分页列表查询
	 *
	 * @param pharmacy
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "药房管理-分页列表查询")
	@ApiOperation(value="药房管理-分页列表查询", notes="药房管理-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(PharmacyReq pharmacy,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize) {
		LambdaQueryWrapper<Pharmacy> lambdaQueryWrapper = new LambdaQueryWrapper<>();
		if(null != pharmacy.getName() && !pharmacy.getName().equals("**")){
			String name = StrUtil.replace(pharmacy.getName(), "*", "");
			lambdaQueryWrapper.like(Pharmacy::getName, name);
		}

//		QueryWrapper<Pharmacy> queryWrapper = QueryGenerator.initQueryWrapper(pharmacy, req.getParameterMap());
		//try {
		//	ZeroyUserinfoBO user = zeroyUserinfoService.getUserInfoBySystemId();
		//	if(!user.checkSystemAdmin()) {
		//		queryWrapper.eq("sys_org_code", user.getSysOrgCode());
		//	}
		//} catch (Exception e) {
		//	log.error(e.getMessage());
		//	return Result.error("查询异常");
		//}
		Page<Pharmacy> page = new Page<>(pageNo, pageSize);
		IPage<Pharmacy> pageList = pharmacyService.page(page, lambdaQueryWrapper);
		pharmacyDecoctingAmountService.fill(pageList.getRecords());
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param pharmacy
	 * @return
	 */
	@AutoLog(value = "药房管理-添加")
	@ApiOperation(value="药房管理-添加", notes="药房管理-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody Pharmacy pharmacy) throws Exception {
		if (pharmacy.getIsMch()!= null && pharmacy.getIsMch()) {
			if (StrUtil.isBlank(pharmacy.getMchId()) || StrUtil.isBlank(pharmacy.getMchKey())) {
				return Result.error("请输入微信收款商户信息");
			}
		}
		pharmacyService.savePharmacy(pharmacy);
		if (pharmacy.getIsEnabled()) {
			boolean back = healthCommissionBaseService.uploadDistributionEnterprises(pharmacy);
			if(!back) {
				return Result.error("卫健委接口调用异常");
			}
		}
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param pharmacy
	 * @return
	 */
	@AutoLog(value = "药房管理-编辑")
	@ApiOperation(value="药房管理-编辑", notes="药房管理-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody Pharmacy pharmacy) throws Exception {
		if (pharmacy.getIsMch()!= null && pharmacy.getIsMch()) {
			if (StrUtil.isBlank(pharmacy.getMchId()) || StrUtil.isBlank(pharmacy.getMchKey())) {
				return Result.error("请输入微信收款商户信息");
			}
		}
		pharmacyService.updatePharmacy(pharmacy);
		boolean back = healthCommissionBaseService.uploadDistributionEnterprises(pharmacy);
		if(!back) {
			return Result.error("卫健委接口调用异常");
		}
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "药房管理-通过id删除")
	@ApiOperation(value="药房管理-通过id删除", notes="药房管理-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam("id") String id) {
		pharmacyService.removeById(id);
		pharmacyDecoctingAmountService.removeByPharmacyId(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "药房管理-批量删除")
	@ApiOperation(value="药房管理-批量删除", notes="药房管理-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.pharmacyService.removeByIds(Arrays.asList(ids.split(",")));
		pharmacyDecoctingAmountService.removeByPharmacyIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "药房管理-通过id查询")
	@ApiOperation(value="药房管理-通过id查询", notes="药房管理-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name = "id") Long id) {
		Pharmacy pharmacy = pharmacyService.getById(id);
		if (pharmacy == null) {
			return Result.error("未找到对应数据");
		}
		pharmacyDecoctingAmountService.fill(pharmacy);
		return Result.OK(pharmacy);
	}

	/**
	 * 查询药房和剂型下对应的每剂代煎费
	 */
	@AutoLog(value = "药房管理-查询药房和剂型下对应的每剂代煎费")
	@ApiOperation(value="药房管理-查询药房和剂型下对应的每剂代煎费", notes="药房管理-查询药房和剂型下对应的每剂代煎费")
	@GetMapping(value = "/queryDecoctingAmount")
	public Result<?> queryDecoctingAmount(@RequestParam("source") Integer source,
										  @RequestParam("drugDosage") String drugDosage) {
		Pharmacy pharmacy = pharmacyService.getBySource(source);
		if (pharmacy == null) {
			return Result.error("未找到对应数据");
		}
		if (pharmacy.getDecoctingType() == null) {
			return Result.OK(BigDecimal.ZERO);
		}else if (pharmacy.getDecoctingType() == Pharmacy.DECOCTING_TYPE_ZERO) {
			return Result.OK(BigDecimal.ZERO);
		} else if (pharmacy.getDecoctingType() == Pharmacy.DECOCTING_TYPE_DOCTOR_ENTER) {
			return Result.OK(BigDecimal.ZERO);
		}
		pharmacyDecoctingAmountService.fill(pharmacy);
		for (PharmacyDecoctingAmountDTO pharmacyDecoctingAmountDTO : pharmacy.getDecoctingAmount()) {
			if (Arrays.asList(pharmacyDecoctingAmountDTO.getDrugDosage()).contains(drugDosage)) {
				return Result.OK(pharmacyDecoctingAmountDTO.getAmount());
			}
		}
		return Result.OK(BigDecimal.ZERO);
	}

	/**
	 * 通过excel导入子药房数据
	 */
	@RequestMapping(value = "/importPharmacySub/{pharmacyId}", method = RequestMethod.POST)
	public Result<?> importPharmacySub(@PathVariable("pharmacyId") Long pharmacyId, MultipartFile file) {
		return pharmacySubService.importPharmacySub(file, pharmacyId);
	}

	/**
	 * 导出excel子药房数据
	 */
	@GetMapping("/exportPharmacySub/{pharmacyId}")
	public ModelAndView exportPharmacySub(@PathVariable("pharmacyId") Long pharmacyId) throws Exception {
		return pharmacySubService.exportPharmacySub(pharmacyId);
	}

}
