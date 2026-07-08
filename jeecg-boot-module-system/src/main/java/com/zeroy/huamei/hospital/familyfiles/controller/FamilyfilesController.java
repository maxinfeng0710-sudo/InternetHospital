package com.zeroy.huamei.hospital.familyfiles.controller;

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

import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import com.zeroy.huamei.hospital.familyfiles.service.IFamilyfilesService;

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
 * @Description: 患者档案关系
 * @Author: zeroy-cloud
 * @Date:   2021-07-14
 * @Version: V1.0
 */
@Api(tags="患者档案关系")
@RestController
@RequestMapping("/familyfiles/familyfiles")
@Slf4j
public class FamilyfilesController extends JeecgController<Familyfiles, IFamilyfilesService> {
	@Autowired
	private IFamilyfilesService familyfilesService;
	@Autowired
	private IZeroyUserinfoService zeroyUserinfoService;

	/**
	 * 分页列表查询
	 *
	 * @param familyfiles
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "患者档案关系-分页列表查询")
	@ApiOperation(value="患者档案关系-分页列表查询", notes="患者档案关系-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(Familyfiles familyfiles,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
//		QueryWrapper<Familyfiles> queryWrapper = QueryGenerator.initQueryWrapper(familyfiles, req.getParameterMap());
		QueryWrapper<Familyfiles> queryWrapper = new QueryWrapper<>();
		Page<Familyfiles> page = new Page<Familyfiles>(pageNo, pageSize);
		IPage<Familyfiles> pageList = familyfilesService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param familyfiles
	 * @return
	 */
	@AutoLog(value = "患者档案关系-添加")
	@ApiOperation(value="患者档案关系-添加", notes="患者档案关系-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody Familyfiles familyfiles) {
		familyfilesService.save(familyfiles);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param familyfiles
	 * @return
	 */
	@AutoLog(value = "患者档案关系-编辑")
	@ApiOperation(value="患者档案关系-编辑", notes="患者档案关系-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody Familyfiles familyfiles) {
		familyfilesService.updateById(familyfiles);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "患者档案关系-通过id删除")
	@ApiOperation(value="患者档案关系-通过id删除", notes="患者档案关系-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		familyfilesService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "患者档案关系-批量删除")
	@ApiOperation(value="患者档案关系-批量删除", notes="患者档案关系-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.familyfilesService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "患者档案关系-通过id查询")
	@ApiOperation(value="患者档案关系-通过id查询", notes="患者档案关系-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		Familyfiles familyfiles = familyfilesService.getById(id);
		if(familyfiles==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(familyfiles);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param familyfiles
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, Familyfiles familyfiles) {
        return super.exportXls(request, familyfiles, Familyfiles.class, "患者档案关系");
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
        return super.importExcel(request, response, Familyfiles.class);
    }

}
