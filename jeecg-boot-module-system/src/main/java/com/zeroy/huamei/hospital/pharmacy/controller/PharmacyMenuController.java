package com.zeroy.huamei.hospital.pharmacy.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyChannelConfig;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyMenu;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyChannelConfigService;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyMenuService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Description: 药房目录
 * @Author: lty
 * @Date: 2024-01-03
 */
@Api(tags="药房目录")
@RestController
@RequestMapping("/pharmacyMenu")
@RequiredArgsConstructor
@Slf4j
public class PharmacyMenuController {
	private final IPharmacyMenuService pharmacyMenuService;

	private final IPharmacyChannelConfigService iPharmacyChannelConfigService;

	/**
	 * 查询所有
	 */
	@AutoLog(value = "药房目录-查询所有")
	@ApiOperation(value="药房目录-查询所有", notes="药房目录-查询所有")
	@GetMapping(value = "/listAll")
	public Result<?> listAll() {
		return Result.OK(pharmacyMenuService.list());
	}

	/**
	 * 查询所有
	 */
	@AutoLog(value = "药房目录-查询某渠道下所有")
	@ApiOperation(value="药房目录-查询某渠道下所有", notes="药房目录-查询某渠道下所有")
	@GetMapping(value = "/listByPharmacyId/{pharmacyId}")
	public Result<?> listByPharmacyId(@PathVariable("pharmacyId") Long pharmacyId) {
		return Result.OK(pharmacyMenuService.list(new LambdaQueryWrapper<PharmacyMenu>().eq(PharmacyMenu::getPharmacyId, pharmacyId)));
	}

	/**
	 * 添加
	 */
	@AutoLog(value = "药房目录-添加")
	@ApiOperation(value = "药房目录-添加", notes = "药房目录-添加")
	@PostMapping
	public Result<?> add(@RequestBody PharmacyMenu menu) {
		pharmacyMenuService.add(menu);
		return Result.OK("添加成功！");
	}

	/**
	 * 编辑
	 */
	@AutoLog(value = "药房目录-编辑")
	@ApiOperation(value = "药房目录-编辑", notes = "药房目录-编辑")
	@PutMapping
	public Result<?> edit(@RequestBody PharmacyMenu menu) {
		pharmacyMenuService.edit(menu);
		return Result.OK("编辑成功!");
	}

	/**
	 * 通过id删除
	 */
	@AutoLog(value = "药房目录-通过id删除")
	@ApiOperation(value = "药房目录-通过id删除", notes = "药房目录-通过id删除")
	@DeleteMapping(value = "/{id}")
	public Result<?> delete(@PathVariable("id") Integer id) {
		PharmacyMenu old = pharmacyMenuService.getById(id);
		if (old.getIsDefault()) {
			return Result.error("默认目录不可删除！");
		}
		if (pharmacyMenuService.countByPharmacyId(old.getPharmacyId()) <= 1) {
			return Result.error("至少保留一个药品目录");
		}
		QueryWrapper<PharmacyChannelConfig> queryWrapper = new QueryWrapper<>();
		queryWrapper.like("menu_ids", id);
		List<PharmacyChannelConfig> pharmacyChannelConfigs = iPharmacyChannelConfigService.list(queryWrapper);
		if(pharmacyChannelConfigs.size() > 0){
			String shopDocString = pharmacyChannelConfigs.stream()
					.map(PharmacyChannelConfig::getShopDoc)
					.filter(Objects::nonNull)
					.collect(Collectors.joining(","));
			return Result.error("此药房目录无法删除，如需删除请先修改药房配置：" + shopDocString);
		}

		pharmacyMenuService.removeById(id);
		return Result.OK("删除成功!");
	}
}
