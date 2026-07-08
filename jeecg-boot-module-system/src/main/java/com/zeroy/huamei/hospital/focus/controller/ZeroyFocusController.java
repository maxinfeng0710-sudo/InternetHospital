package com.zeroy.huamei.hospital.focus.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.core.conditions.query.Query;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import com.zeroy.huamei.hospital.focus.entity.ZeroyFocus;
import com.zeroy.huamei.hospital.focus.service.IZeroyFocusService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;

 /**
 * @Description: 用户关注
 * @Author: zeroy-cloud
 * @Date:   2022-04-12
 * @Version: V1.0
 */
@Api(tags="用户关注")
@RestController
@RequestMapping("/focus/zeroyFocus")
@Slf4j
public class ZeroyFocusController extends JeecgController<ZeroyFocus, IZeroyFocusService> {
	@Autowired
	private IZeroyFocusService zeroyFocusService;

	/**
	 * 分页列表查询
	 *
	 * @param zeroyFocus
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "用户关注-分页列表查询")
	@ApiOperation(value="用户关注-分页列表查询", notes="用户关注-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(ZeroyFocus zeroyFocus,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
//		QueryWrapper<ZeroyFocus> queryWrapper = QueryGenerator.initQueryWrapper(zeroyFocus, req.getParameterMap());
		QueryWrapper<ZeroyFocus> queryWrapper = new QueryWrapper<>();
		Page<ZeroyFocus> page = new Page<ZeroyFocus>(pageNo, pageSize);
		IPage<ZeroyFocus> pageList = zeroyFocusService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param zeroyFocus
	 * @return
	 */
	@AutoLog(value = "用户关注-添加")
	@ApiOperation(value="用户关注-添加", notes="用户关注-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody ZeroyFocus zeroyFocus) {
		zeroyFocusService.save(zeroyFocus);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param zeroyFocus
	 * @return
	 */
	@AutoLog(value = "用户关注-编辑")
	@ApiOperation(value="用户关注-编辑", notes="用户关注-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody ZeroyFocus zeroyFocus) {
		zeroyFocusService.updateById(zeroyFocus);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "用户关注-通过id删除")
	@ApiOperation(value="用户关注-通过id删除", notes="用户关注-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		zeroyFocusService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "用户关注-批量删除")
	@ApiOperation(value="用户关注-批量删除", notes="用户关注-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.zeroyFocusService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "用户关注-通过id查询")
	@ApiOperation(value="用户关注-通过id查询", notes="用户关注-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		ZeroyFocus zeroyFocus = zeroyFocusService.getById(id);
		if(zeroyFocus==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(zeroyFocus);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param zeroyFocus
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ZeroyFocus zeroyFocus) {
        return super.exportXls(request, zeroyFocus, ZeroyFocus.class, "用户关注");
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
        return super.importExcel(request, response, ZeroyFocus.class);
    }

}
