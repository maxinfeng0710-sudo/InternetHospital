package com.zeroy.huamei.hospital.appAgreement.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.appAgreement.entity.ZeroyAppAgreement;
import com.zeroy.huamei.hospital.appAgreement.service.IZeroyAppAgreementService;
import com.zeroy.huamei.hospital.inter.service.HealthCommissionBaseService;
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

 /**
 * @Description: 客户端用户协议
 * @Author: zeroy-cloud
 * @Date:   2022-05-19
 * @Version: V1.0
 */
@Api(tags="客户端用户协议")
@RestController
@RequestMapping("/appAgreement")
@Slf4j
public class ZeroyAppAgreementController extends JeecgController<ZeroyAppAgreement, IZeroyAppAgreementService> {
	@Autowired
	private IZeroyAppAgreementService zeroyAppAgreementService;
	@Autowired
	private HealthCommissionBaseService healthCommissionBaseService;
	@Autowired
	private IZeroyUserinfoService zeroyUserinfoService;

	/**
	 * 分页列表查询
	 *
	 * @param zeroyAppAgreement
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "客户端用户协议-分页列表查询")
	@ApiOperation(value="客户端用户协议-分页列表查询", notes="客户端用户协议-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(ZeroyAppAgreement zeroyAppAgreement,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
//		QueryWrapper<ZeroyAppAgreement> queryWrapper = QueryGenerator.initQueryWrapper(zeroyAppAgreement, req.getParameterMap());
		QueryWrapper<ZeroyAppAgreement> queryWrapper = new QueryWrapper<>();
		try {
			ZeroyUserinfoBO user = zeroyUserinfoService.getUserInfoBySystemId();
			if(!user.checkSystemAdmin()) {
				queryWrapper.eq("sys_org_code", user.getSysOrgCode());
			}
		} catch (Exception e) {
			log.error(e.getMessage());
			return Result.error("查询异常");
		}
		Page<ZeroyAppAgreement> page = new Page<>(pageNo, pageSize);
		IPage<ZeroyAppAgreement> pageList = zeroyAppAgreementService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param zeroyAppAgreement
	 * @return
	 */
	@AutoLog(value = "客户端用户协议-添加")
	@ApiOperation(value="客户端用户协议-添加", notes="客户端用户协议-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody ZeroyAppAgreement zeroyAppAgreement) {
		zeroyAppAgreementService.save(zeroyAppAgreement);

		//获取当前用户
	//	LoginUser sysUser = (LoginUser)SecurityUtils.getSubject().getPrincipal();
		boolean back = healthCommissionBaseService.pushUserAgreement(zeroyAppAgreement);
		if(!back) {
			return Result.error("卫健委接口调用异常");
		}
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param zeroyAppAgreement
	 * @return
	 */
	@AutoLog(value = "客户端用户协议-编辑")
	@ApiOperation(value="客户端用户协议-编辑", notes="客户端用户协议-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody ZeroyAppAgreement zeroyAppAgreement) {
		zeroyAppAgreementService.updateById(zeroyAppAgreement);

		//获取当前用户
	//	LoginUser sysUser = (LoginUser)SecurityUtils.getSubject().getPrincipal();
		boolean back = healthCommissionBaseService.pushUserAgreement(zeroyAppAgreement);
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
	@AutoLog(value = "客户端用户协议-通过id删除")
	@ApiOperation(value="客户端用户协议-通过id删除", notes="客户端用户协议-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		zeroyAppAgreementService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "客户端用户协议-批量删除")
	@ApiOperation(value="客户端用户协议-批量删除", notes="客户端用户协议-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.zeroyAppAgreementService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "客户端用户协议-通过id查询")
	@ApiOperation(value="客户端用户协议-通过id查询", notes="客户端用户协议-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		ZeroyAppAgreement zeroyAppAgreement = zeroyAppAgreementService.getById(id);
		if(zeroyAppAgreement==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(zeroyAppAgreement);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param zeroyAppAgreement
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ZeroyAppAgreement zeroyAppAgreement) {
        return super.exportXls(request, zeroyAppAgreement, ZeroyAppAgreement.class, "客户端用户协议");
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
        return super.importExcel(request, response, ZeroyAppAgreement.class);
    }

}
