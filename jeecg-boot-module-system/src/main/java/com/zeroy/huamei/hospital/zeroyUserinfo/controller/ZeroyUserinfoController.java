package com.zeroy.huamei.hospital.zeroyUserinfo.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.zeroyUserinfo.bo.ZeroyUserinfoBO;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.ZeroyUserinfo;
import com.zeroy.huamei.hospital.zeroyUserinfo.req.ZeroyUserinfoReq;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.encryption.AesEncryptUtil;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;

/**
 * @Description: 医生账户
 * @Author: zeroy-cloud
 * @Date:   2021-07-04
 * @Version: V1.0
 */
@Api(tags="医生账户")
@RestController
@RequestMapping("/zeroyUserinfo")
@Slf4j
@RequiredArgsConstructor
public class ZeroyUserinfoController extends JeecgController<ZeroyUserinfo, IZeroyUserinfoService> {

	private final IZeroyUserinfoService zeroyUserinfoService;

	/**
	 * 分页列表查询
	 *
	 * @param zeroyUserinfo
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "医生账户-分页列表查询")
	@ApiOperation(value="医生账户-分页列表查询", notes="医生账户-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(ZeroyUserinfoReq zeroyUserinfo,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize) {
		QueryWrapper<ZeroyUserinfo> queryWrapper = new QueryWrapper<>();
		if(null != zeroyUserinfo.getUserAccount() && !zeroyUserinfo.getUserAccount().equals("**")){
			String userAccount = StrUtil.replace(zeroyUserinfo.getUserAccount(), "*", "");
			queryWrapper.like("user_account", userAccount);
		}
		if(null != zeroyUserinfo.getUserName() && !zeroyUserinfo.getUserName().equals("**")){
			String userName = StrUtil.replace(zeroyUserinfo.getUserName(), "*", "");
			queryWrapper.like("user_name", userName);
		}
		if(null != zeroyUserinfo.getOrganizationId()){
			queryWrapper.eq("organization_id", zeroyUserinfo.getOrganizationId());
		}

//		QueryWrapper<ZeroyUserinfo> queryWrapper = QueryGenerator.initQueryWrapper(zeroyUserinfo, req.getParameterMap());

		LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		String sysOrgCode = sysUser.getOrgCode();

		try {
			ZeroyUserinfoBO user = zeroyUserinfoService.getUserInfoBySystemId();
			if(!user.checkSystemAdmin()) {
				queryWrapper.eq("A.sys_org_code", sysOrgCode);
			}
		} catch (Exception e) {
			log.error(e.getMessage());
			return Result.error("查询异常");
		}

		if(queryWrapper.getExpression().getOrderBy().size()>0)queryWrapper.getExpression().getOrderBy().remove(0); //去掉createtime排序
		queryWrapper.orderByDesc("A.create_time");

		Page<ZeroyUserinfo> page = new Page<>(pageNo, pageSize);
		IPage<ZeroyUserinfo> pageList = zeroyUserinfoService.newPage(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param zeroyUserinfo
	 * @return
	 */
	@AutoLog(value = "医生账户-添加")
	@ApiOperation(value="医生账户-添加", notes="医生账户-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody ZeroyUserinfo zeroyUserinfo) throws Exception {
		zeroyUserinfo.setTelephone(AesEncryptUtil.encrypt(zeroyUserinfo.getTelephoneDesEncrypt()));
		boolean result = zeroyUserinfoService.add(zeroyUserinfo);
		if(!result){
			return Result.error("添加失败");
		}
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param zeroyUserinfo
	 * @return
	 */
	@AutoLog(value = "医生账户-编辑")
	@ApiOperation(value="医生账户-编辑", notes="医生账户-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody ZeroyUserinfo zeroyUserinfo) throws Exception {
		zeroyUserinfo.setTelephone(AesEncryptUtil.encrypt(zeroyUserinfo.getTelephoneDesEncrypt()));
		zeroyUserinfoService.edit(zeroyUserinfo);
		return Result.OK("编辑成功!");
	}

	///**
	// *   通过id删除
	// *
	// * @param id
	// * @return
	// */
	//@AutoLog(value = "医生账户-通过id删除")
	//@ApiOperation(value="医生账户-通过id删除", notes="医生账户-通过id删除")
	//@DeleteMapping(value = "/delete")
	//public Result<?> delete(@RequestParam(name="id",required=true) String id) {
	//	ZeroyUserinfo zeroyUserinfo = zeroyUserinfoService.getById(id);
	//	if(StringUtils.isBlank(zeroyUserinfo.getSystemId())) {
	//		Result.error("系统异常");
	//	}
	//	sysBaseAPI.deleteDoctor(zeroyUserinfo.getSystemId());
	//	zeroyUserinfo.setDeletemark(1);
	//	zeroyUserinfo.setIsopen(0);
	//	zeroyUserinfoService.updateById(zeroyUserinfo);
	//	//zeroyUserinfoService.removeById(id);
	//	return Result.OK("删除成功!");
	//}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "医生账户-批量删除")
	@ApiOperation(value="医生账户-批量删除", notes="医生账户-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.zeroyUserinfoService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "医生账户-通过id查询")
	@ApiOperation(value="医生账户-通过id查询", notes="医生账户-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		ZeroyUserinfo zeroyUserinfo = zeroyUserinfoService.getById(id);
		if(zeroyUserinfo==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(zeroyUserinfo);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param zeroyUserinfo
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ZeroyUserinfo zeroyUserinfo) {
        return super.exportXls(request, zeroyUserinfo, ZeroyUserinfo.class, "医生账户");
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
        return super.importExcel(request, response, ZeroyUserinfo.class);
    }

}
