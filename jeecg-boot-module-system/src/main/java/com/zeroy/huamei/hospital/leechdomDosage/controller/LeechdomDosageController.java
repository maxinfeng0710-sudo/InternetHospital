package com.zeroy.huamei.hospital.leechdomDosage.controller;

import com.zeroy.huamei.hospital.leechdomDosage.entity.LeechdomDosage;
import com.zeroy.huamei.hospital.leechdomDosage.service.ILeechdomDosageService;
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
 * @Description: 药品剂型
 * @Author: zeroy-cloud
 * @Date:   2021-07-04
 * @Version: V1.0
 */
@Api(tags="药品剂型")
@RestController
@RequestMapping("/leechdomDosage/leechdomDosage")
@Slf4j
public class LeechdomDosageController extends JeecgController<LeechdomDosage, ILeechdomDosageService> {
	@Autowired
	private ILeechdomDosageService leechdomDosageService;
	@Autowired
	private IZeroyUserinfoService zeroyUserinfoService;
	
	///**
	// * 分页列表查询
	// *
	// * @param leechdomDosage
	// * @param pageNo
	// * @param pageSize
	// * @param req
	// * @return
	// */
	//@AutoLog(value = "药品剂型-分页列表查询")
	//@ApiOperation(value="药品剂型-分页列表查询", notes="药品剂型-分页列表查询")
	//@GetMapping(value = "/list")
	//public Result<?> queryPageList(LeechdomDosage leechdomDosage,
	//							   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
	//							   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
	//							   HttpServletRequest req) {
	//	QueryWrapper<LeechdomDosage> queryWrapper = QueryGenerator.initQueryWrapper(leechdomDosage, req.getParameterMap());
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
	//	Page<LeechdomDosage> page = new Page<LeechdomDosage>(pageNo, pageSize);
	//	IPage<LeechdomDosage> pageList = leechdomDosageService.page(page, queryWrapper);
	//	return Result.OK(pageList);
	//}
	
	/**
	 *   添加
	 *
	 * @param leechdomDosage
	 * @return
	 */
	@AutoLog(value = "药品剂型-添加")
	@ApiOperation(value="药品剂型-添加", notes="药品剂型-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody LeechdomDosage leechdomDosage) {
		leechdomDosageService.save(leechdomDosage);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param leechdomDosage
	 * @return
	 */
	@AutoLog(value = "药品剂型-编辑")
	@ApiOperation(value="药品剂型-编辑", notes="药品剂型-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody LeechdomDosage leechdomDosage) {
		leechdomDosageService.updateById(leechdomDosage);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "药品剂型-通过id删除")
	@ApiOperation(value="药品剂型-通过id删除", notes="药品剂型-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		leechdomDosageService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "药品剂型-批量删除")
	@ApiOperation(value="药品剂型-批量删除", notes="药品剂型-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.leechdomDosageService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "药品剂型-通过id查询")
	@ApiOperation(value="药品剂型-通过id查询", notes="药品剂型-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		LeechdomDosage leechdomDosage = leechdomDosageService.getById(id);
		if(leechdomDosage==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(leechdomDosage);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param leechdomDosage
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, LeechdomDosage leechdomDosage) {
        return super.exportXls(request, leechdomDosage, LeechdomDosage.class, "药品剂型");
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
        return super.importExcel(request, response, LeechdomDosage.class);
    }

}
