package com.zeroy.huamei.hospital.hcInterface.controller;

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
import com.zeroy.huamei.hospital.hcInterface.entity.ZeroyHcInterface;
import com.zeroy.huamei.hospital.hcInterface.service.IZeroyHcInterfaceService;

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
 * @Description: 卫健委接口调用记录
 * @Author: zeroy-cloud
 * @Date:   2022-05-17
 * @Version: V1.0
 */
@Api(tags="卫健委接口调用记录")
@RestController
@RequestMapping("/hcInterface/zeroyHcInterface")
@Slf4j
public class ZeroyHcInterfaceController extends JeecgController<ZeroyHcInterface, IZeroyHcInterfaceService> {
	@Autowired
	private IZeroyHcInterfaceService zeroyHcInterfaceService;

	/**
	 * 分页列表查询
	 *
	 * @param zeroyHcInterface
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "卫健委接口调用记录-分页列表查询")
	@ApiOperation(value="卫健委接口调用记录-分页列表查询", notes="卫健委接口调用记录-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(ZeroyHcInterface zeroyHcInterface,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
//		QueryWrapper<ZeroyHcInterface> queryWrapper = QueryGenerator.initQueryWrapper(zeroyHcInterface, req.getParameterMap());
		QueryWrapper<ZeroyHcInterface> queryWrapper = new QueryWrapper<>();
		Page<ZeroyHcInterface> page = new Page<ZeroyHcInterface>(pageNo, pageSize);
		IPage<ZeroyHcInterface> pageList = zeroyHcInterfaceService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param zeroyHcInterface
	 * @return
	 */
	@AutoLog(value = "卫健委接口调用记录-添加")
	@ApiOperation(value="卫健委接口调用记录-添加", notes="卫健委接口调用记录-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody ZeroyHcInterface zeroyHcInterface) {
		zeroyHcInterfaceService.save(zeroyHcInterface);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param zeroyHcInterface
	 * @return
	 */
	@AutoLog(value = "卫健委接口调用记录-编辑")
	@ApiOperation(value="卫健委接口调用记录-编辑", notes="卫健委接口调用记录-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody ZeroyHcInterface zeroyHcInterface) {
		zeroyHcInterfaceService.updateById(zeroyHcInterface);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "卫健委接口调用记录-通过id删除")
	@ApiOperation(value="卫健委接口调用记录-通过id删除", notes="卫健委接口调用记录-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		zeroyHcInterfaceService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "卫健委接口调用记录-批量删除")
	@ApiOperation(value="卫健委接口调用记录-批量删除", notes="卫健委接口调用记录-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.zeroyHcInterfaceService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "卫健委接口调用记录-通过id查询")
	@ApiOperation(value="卫健委接口调用记录-通过id查询", notes="卫健委接口调用记录-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		ZeroyHcInterface zeroyHcInterface = zeroyHcInterfaceService.getById(id);
		if(zeroyHcInterface==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(zeroyHcInterface);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param zeroyHcInterface
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ZeroyHcInterface zeroyHcInterface) {
        return super.exportXls(request, zeroyHcInterface, ZeroyHcInterface.class, "卫健委接口调用记录");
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
        return super.importExcel(request, response, ZeroyHcInterface.class);
    }

}
