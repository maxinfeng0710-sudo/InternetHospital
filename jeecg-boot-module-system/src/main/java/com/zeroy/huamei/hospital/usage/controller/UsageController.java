package com.zeroy.huamei.hospital.usage.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.usage.entity.Usage;
import com.zeroy.huamei.hospital.usage.req.UsageReq;
import com.zeroy.huamei.hospital.usage.service.IUsageService;
import com.zeroy.huamei.hospital.zeroyUserinfo.bo.ZeroyUserinfoBO;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.List;

/**
 * @Description: 用法定义
 * @Author: zeroy-cloud
 * @Date:   2021-07-04
 * @Version: V1.0
 */
@Api(tags="用法定义")
@RestController
@RequestMapping("/usage")
@Slf4j
public class UsageController extends JeecgController<Usage, IUsageService> {
	@Autowired
	private IUsageService usageService;
	@Autowired
	private IZeroyUserinfoService zeroyUserinfoService;

	 /**
	  * 分页列表查询
	  *
	  * @param usage
	  * @param pageNo
	  * @param pageSize
	  * @param req
	  * @return
	  */
	 @AutoLog(value = "用法定义-分页列表查询")
	 @ApiOperation(value="用法定义-分页列表查询", notes="用法定义-分页列表查询")
	 @GetMapping(value = "/list")
	 public Result<?> queryPageList(UsageReq usage,
									@RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
									@RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
									HttpServletRequest req) {
//		 QueryWrapper<Usage> queryWrapper = QueryGenerator.initQueryWrapper(usage, req.getParameterMap());
		 QueryWrapper<Usage> queryWrapper = new QueryWrapper<>();
		 if(null != usage.getSpellno() && !usage.getSpellno().equals("**")){
			 String spellno = StrUtil.replace(usage.getSpellno(), "*", "");
			 queryWrapper.like("SPELLNO", spellno);
		 }
		 if(null != usage.getMedusage() && !usage.getMedusage().equals("**")){
			 String medusage = StrUtil.replace(usage.getMedusage(), "*", "");
			 queryWrapper.like("MEDUSAGE", medusage);
		 }
		 try {
			 ZeroyUserinfoBO user = zeroyUserinfoService.getUserInfoBySystemId();
			 if(!user.checkSystemAdmin()) {
				 queryWrapper.eq("sys_org_code", user.getSysOrgCode());
			 }
		 } catch (Exception e) {
			 log.error(e.getMessage());
			 return Result.error("查询异常");
		 }
		 Page<Usage> page = new Page<Usage>(pageNo, pageSize);
		 IPage<Usage> pageList = usageService.page(page, queryWrapper);
		 return Result.OK(pageList);
	 }

	 @AutoLog(value = "用法定义")
	 @ApiOperation(value="用法定义", notes="用法定义")
	 @GetMapping(value = "/getDrugUsages")
	 public Result<?> getDrugUsages(@RequestParam("hospitalCode") String hospitalCode,
									@RequestParam("type") String type) {
		 List<Usage> list = usageService.list(
				 new LambdaQueryWrapper<Usage>()
						 .eq(Usage::getSysOrgCode, hospitalCode)
						 .eq(Usage::getHerbsself, type)
		 );
		 return Result.OK(list);
	 }

	/**
	 *   添加
	 *
	 * @param usage
	 * @return
	 */
	@AutoLog(value = "用法定义-添加")
	@ApiOperation(value="用法定义-添加", notes="用法定义-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody Usage usage) {
		usageService.save(usage);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param usage
	 * @return
	 */
	@AutoLog(value = "用法定义-编辑")
	@ApiOperation(value="用法定义-编辑", notes="用法定义-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody Usage usage) {
		usageService.updateById(usage);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "用法定义-通过id删除")
	@ApiOperation(value="用法定义-通过id删除", notes="用法定义-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		usageService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "用法定义-批量删除")
	@ApiOperation(value="用法定义-批量删除", notes="用法定义-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.usageService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "用法定义-通过id查询")
	@ApiOperation(value="用法定义-通过id查询", notes="用法定义-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		Usage usage = usageService.getById(id);
		if(usage==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(usage);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param usage
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, Usage usage) {
        return super.exportXls(request, usage, Usage.class, "用法定义");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, Usage.class);
    }

}
