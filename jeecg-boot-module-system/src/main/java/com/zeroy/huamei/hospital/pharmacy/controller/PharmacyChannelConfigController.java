package com.zeroy.huamei.hospital.pharmacy.controller;

import com.zeroy.huamei.hospital.pharmacy.dto.PharmacyChannelConfigDTO;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyChannelConfig;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyChannelConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * @Description: 药房目录分渠道配置
 * @Author: lty
 * @Date: 2024-01-03
 */
@Api(tags="药房目录分渠道配置")
@RestController
@RequestMapping("/pharmacyChannelConfig")
@RequiredArgsConstructor
@Slf4j
public class PharmacyChannelConfigController {

	private final IPharmacyChannelConfigService pharmacyChannelConfigService;

	/**
	 * 根据渠道号查询配置
	 */
	@AutoLog(value = "药房目录分渠道配置-根据渠道号查询配置")
	@ApiOperation(value="药房目录分渠道配置-根据渠道号查询配置", notes="药房目录分渠道配置-根据渠道号查询配置")
	@GetMapping(value = "/getByChannel/{channel}")
	public Result<?> getByChannel(@PathVariable("channel") String channel) {
		PharmacyChannelConfig config = pharmacyChannelConfigService.getByChannel(channel);
		return Result.OK(new PharmacyChannelConfigDTO(config, channel));
	}

	/**
	 *  编辑
	 */
	@AutoLog(value = "药房目录分渠道配置-编辑")
	@ApiOperation(value="药房目录分渠道配置-编辑", notes="药房目录分渠道配置-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody @Validated PharmacyChannelConfigDTO dto) throws Exception {
		log.info(dto.toString());
		pharmacyChannelConfigService.edit(dto);
		return Result.OK("编辑成功!");
	}
}
