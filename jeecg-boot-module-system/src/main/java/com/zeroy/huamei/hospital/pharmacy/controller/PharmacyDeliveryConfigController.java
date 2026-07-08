package com.zeroy.huamei.hospital.pharmacy.controller;

import com.zeroy.huamei.hospital.pharmacy.dto.PharmacyDeliveryConfigDTO;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyDeliveryConfigService;
import com.zeroy.huamei.hospital.pharmacy.vo.PharmacyDeliveryConfigVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.springframework.web.bind.annotation.*;

/**
 * @Description: 药房配送范围配置表
 * @Author: lty
 * @Date: 2024-11-05
 */
@Api(tags="药房管理")
@RestController
@RequestMapping("/pharmacyDeliveryConfig")
@RequiredArgsConstructor
@Slf4j
public class PharmacyDeliveryConfigController {

	private final IPharmacyDeliveryConfigService pharmacyDeliveryConfigService;

	@AutoLog(value = "药房配送范围配置表-编辑")
	@ApiOperation(value="药房配送范围配置表-编辑", notes="药房配送范围配置表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody PharmacyDeliveryConfigDTO dto) throws Exception {
		pharmacyDeliveryConfigService.edit(dto);
		return Result.OK("编辑成功!");
	}

	@AutoLog(value = "药房配送范围配置表-通过药房id查询")
	@ApiOperation(value="药房配送范围配置表-通过药房id查询", notes="药房配送范围配置表-通过药房id查询")
	@GetMapping(value = "/queryByPharmacyId")
	public Result<?> queryByPharmacyId(@RequestParam(name = "pharmacyId") Long pharmacyId) {
		PharmacyDeliveryConfigVO pharmacyDeliveryConfig = pharmacyDeliveryConfigService.getByPharmacyId(pharmacyId);
		return Result.OK(pharmacyDeliveryConfig);
	}

}
