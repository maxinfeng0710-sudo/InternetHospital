package com.zeroy.huamei.hospital.address.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.address.entity.PersonAddress;
import com.zeroy.huamei.hospital.address.service.IPersonAddressService;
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
 * @Description: 用户地址
 * @Author: zeroy-cloud
 * @Date:   2022-03-24
 * @Version: V1.0
 */
@Api(tags="用户地址")
@RestController
@RequestMapping("/apply/apply")
@Slf4j
public class AddressController extends JeecgController<PersonAddress, IPersonAddressService> {
	@Autowired
	private IPersonAddressService applyService;

	/**
	 * 分页列表查询
	 *
	 * @param apply
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "用户地址-分页列表查询")
	@ApiOperation(value="用户地址-分页列表查询", notes="用户地址-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(PersonAddress apply,
                                   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                                   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
                                   HttpServletRequest req) {
//		QueryWrapper<PersonAddress> queryWrapper = QueryGenerator.initQueryWrapper(apply, req.getParameterMap());
		QueryWrapper<PersonAddress> queryWrapper = new QueryWrapper<>();
		Page<PersonAddress> page = new Page<PersonAddress>(pageNo, pageSize);
		IPage<PersonAddress> pageList = applyService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param apply
	 * @return
	 */
	@AutoLog(value = "用户地址-添加")
	@ApiOperation(value="用户地址-添加", notes="用户地址-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody PersonAddress apply) {
		applyService.save(apply);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param apply
	 * @return
	 */
	@AutoLog(value = "用户地址-编辑")
	@ApiOperation(value="用户地址-编辑", notes="用户地址-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody PersonAddress apply) {
		applyService.updateById(apply);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "用户地址-通过id删除")
	@ApiOperation(value="用户地址-通过id删除", notes="用户地址-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		applyService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "用户地址-批量删除")
	@ApiOperation(value="用户地址-批量删除", notes="用户地址-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.applyService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "用户地址-通过id查询")
	@ApiOperation(value="用户地址-通过id查询", notes="用户地址-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		PersonAddress apply = applyService.getById(id);
		if(apply==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(apply);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param apply
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, PersonAddress apply) {
        return super.exportXls(request, apply, PersonAddress.class, "用户地址");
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
        return super.importExcel(request, response, PersonAddress.class);
    }

}
