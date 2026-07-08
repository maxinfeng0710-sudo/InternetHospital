package com.zeroy.huamei.hospital.evaluation.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.evaluation.entity.ZeroyEvaluation;
import com.zeroy.huamei.hospital.evaluation.service.IZeroyEvaluationService;
import com.zeroy.huamei.hospital.evaluation.vo.ZeroyEvaluationPageVO;
import com.zeroy.huamei.hospital.evaluation.vo.ZeroySatisfactionCountVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;

 /**
 * @Description: 用户评价
 * @Author: zeroy-cloud
 * @Date:   2022-11-03
 * @Version: V1.0
 */
@Api(tags="用户评价")
@RestController
@RequestMapping("/evaluation")
@RequiredArgsConstructor
@Slf4j
public class ZeroyEvaluationController extends JeecgController<ZeroyEvaluation, IZeroyEvaluationService> {

	private final IZeroyEvaluationService zeroyEvaluationService;

	/**
	 * 分页列表查询
	 */
	@AutoLog(value = "用户评价-分页列表查询")
	@ApiOperation(value="用户评价-分页列表查询", notes="用户评价-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(@RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize) {
		Page<ZeroyEvaluationPageVO> page = new Page<>(pageNo, pageSize);
		IPage<ZeroyEvaluationPageVO> pageList = zeroyEvaluationService.queryPageList(page);
		return Result.OK(pageList);
	}

	 /**
	  * 数据统计
	  */
	 @AutoLog(value = "用户评价-数据统计")
	 @ApiOperation(value="用户评价-数据统计", notes="用户评价-数据统计")
	 @GetMapping(value = "/querySatisfactionCount")
	 public Result<?> querySatisfactionCount() {
		 ZeroySatisfactionCountVO list = zeroyEvaluationService.querySatisfactionCount();
		 return Result.OK(list);
	 }

	/**
	 *   添加
	 *
	 * @param zeroyEvaluation
	 * @return
	 */
	@AutoLog(value = "用户评价-添加")
	@ApiOperation(value="用户评价-添加", notes="用户评价-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody ZeroyEvaluation zeroyEvaluation) {
		zeroyEvaluationService.save(zeroyEvaluation);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param zeroyEvaluation
	 * @return
	 */
	@AutoLog(value = "用户评价-编辑")
	@ApiOperation(value="用户评价-编辑", notes="用户评价-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody ZeroyEvaluation zeroyEvaluation) {
		zeroyEvaluationService.updateById(zeroyEvaluation);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "用户评价-通过id删除")
	@ApiOperation(value="用户评价-通过id删除", notes="用户评价-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		zeroyEvaluationService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "用户评价-批量删除")
	@ApiOperation(value="用户评价-批量删除", notes="用户评价-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.zeroyEvaluationService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "用户评价-通过id查询")
	@ApiOperation(value="用户评价-通过id查询", notes="用户评价-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		ZeroyEvaluation zeroyEvaluation = zeroyEvaluationService.getById(id);
		if(zeroyEvaluation==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(zeroyEvaluation);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param zeroyEvaluation
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ZeroyEvaluation zeroyEvaluation) {
        return super.exportXls(request, zeroyEvaluation, ZeroyEvaluation.class, "用户评价");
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
        return super.importExcel(request, response, ZeroyEvaluation.class);
    }

	 /**
	  * 获取医生的评论列表
	  * @param did 医生ID
	  * @return
	  */
	 @GetMapping(value = "/getEvaluationByDoctorId")
	 public Result<?> getEvaluationByDoctorId(@RequestParam(value = "did") Long did) {
		 return Result.OK(zeroyEvaluationService.getEvaluationByDoctorId(did));
	 }

}
