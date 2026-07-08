package com.zeroy.huamei.hospital.leechdomPurpose.controller;

import com.zeroy.huamei.hospital.leechdomPurpose.entity.LeechdomPurpose;
import com.zeroy.huamei.hospital.leechdomPurpose.service.ILeechdomPurposeService;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;

 /**
 * @Description: 药品用途
 * @Author: zeroy-cloud
 * @Date:   2021-07-04
 * @Version: V1.0
 */
@Api(tags="药品用途")
@RestController
@RequestMapping("/leechdomPurpose/leechdomPurpose")
@Slf4j
public class LeechdomPurposeController extends JeecgController<LeechdomPurpose, ILeechdomPurposeService> {
	@Autowired
	private ILeechdomPurposeService leechdomPurposeService;
	@Autowired
	private IZeroyUserinfoService zeroyUserinfoService;
	
	///**
	// * 分页列表查询
	// *
	// * @param leechdomPurpose
	// * @param pageNo
	// * @param pageSize
	// * @param req
	// * @return
	// */
	//@AutoLog(value = "药品用途-分页列表查询")
	//@ApiOperation(value="药品用途-分页列表查询", notes="药品用途-分页列表查询")
	//@GetMapping(value = "/list")
	//public Result<?> queryPageList(LeechdomPurpose leechdomPurpose,
	//							   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
	//							   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
	//							   HttpServletRequest req) {
	//	QueryWrapper<LeechdomPurpose> queryWrapper = QueryGenerator.initQueryWrapper(leechdomPurpose, req.getParameterMap());
	//	try {
	//		ZeroyUserinfo user = zeroyUserinfoService.getUserInfoBySystemid();
	//		if(!user.checkSystemAdmin()) {
	//			queryWrapper.eq("sys_org_code", user.getSysOrgCode());
	//		}
	//	} catch (Exception e) {
	//		// TODO Auto-generated catch block
	//		log.error(e.getMessage());
	//		return Result.error("查询异常");
	//	}
	//	Page<LeechdomPurpose> page = new Page<LeechdomPurpose>(pageNo, pageSize);
	//	IPage<LeechdomPurpose> pageList = leechdomPurposeService.page(page, queryWrapper);
	//	return Result.OK(pageList);
	//}
	
	/**
	 *   添加
	 *
	 * @param leechdomPurpose
	 * @return
	 */
	@AutoLog(value = "药品用途-添加")
	@ApiOperation(value="药品用途-添加", notes="药品用途-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody LeechdomPurpose leechdomPurpose) {
		leechdomPurposeService.save(leechdomPurpose);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param leechdomPurpose
	 * @return
	 */
	@AutoLog(value = "药品用途-编辑")
	@ApiOperation(value="药品用途-编辑", notes="药品用途-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody LeechdomPurpose leechdomPurpose) {
		leechdomPurposeService.updateById(leechdomPurpose);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "药品用途-通过id删除")
	@ApiOperation(value="药品用途-通过id删除", notes="药品用途-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		leechdomPurposeService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "药品用途-批量删除")
	@ApiOperation(value="药品用途-批量删除", notes="药品用途-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.leechdomPurposeService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "药品用途-通过id查询")
	@ApiOperation(value="药品用途-通过id查询", notes="药品用途-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		LeechdomPurpose leechdomPurpose = leechdomPurposeService.getById(id);
		if(leechdomPurpose==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(leechdomPurpose);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param leechdomPurpose
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, LeechdomPurpose leechdomPurpose) {
        return super.exportXls(request, leechdomPurpose, LeechdomPurpose.class, "药品用途");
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
        return super.importExcel(request, response, LeechdomPurpose.class);
    }

}
