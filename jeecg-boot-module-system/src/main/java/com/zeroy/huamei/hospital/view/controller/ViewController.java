package com.zeroy.huamei.hospital.view.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import com.zeroy.huamei.hospital.view.entity.View;
import com.zeroy.huamei.hospital.view.service.IViewService;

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
 * @Description: 浏览记录
 * @Author: zeroy-cloud
 * @Date:   2022-03-23
 * @Version: V1.0
 */
@Api(tags="浏览记录")
@RestController
@RequestMapping("/view/view")
@Slf4j
public class ViewController extends JeecgController<View, IViewService> {
	@Autowired
	private IViewService viewService;

	/**
	 * 分页列表查询
	 *
	 * @param view
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "浏览记录-分页列表查询")
	@ApiOperation(value="浏览记录-分页列表查询", notes="浏览记录-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(View view,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
//		QueryWrapper<View> queryWrapper = QueryGenerator.initQueryWrapper(view, req.getParameterMap());
		QueryWrapper<View> queryWrapper = new QueryWrapper<>();
		Page<View> page = new Page<View>(pageNo, pageSize);
		IPage<View> pageList = viewService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param view
	 * @return
	 */
	@AutoLog(value = "浏览记录-添加")
	@ApiOperation(value="浏览记录-添加", notes="浏览记录-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody View view) {
		viewService.save(view);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param view
	 * @return
	 */
	@AutoLog(value = "浏览记录-编辑")
	@ApiOperation(value="浏览记录-编辑", notes="浏览记录-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody View view) {
		viewService.updateById(view);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "浏览记录-通过id删除")
	@ApiOperation(value="浏览记录-通过id删除", notes="浏览记录-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		viewService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "浏览记录-批量删除")
	@ApiOperation(value="浏览记录-批量删除", notes="浏览记录-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.viewService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "浏览记录-通过id查询")
	@ApiOperation(value="浏览记录-通过id查询", notes="浏览记录-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		View view = viewService.getById(id);
		if(view==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(view);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param view
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, View view) {
        return super.exportXls(request, view, View.class, "浏览记录");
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
        return super.importExcel(request, response, View.class);
    }

}
