package com.zeroy.huamei.hospital.prscriptionauditopinion.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.prscriptionauditopinion.entity.Prscriptionauditopinion;
import com.zeroy.huamei.hospital.prscriptionauditopinion.service.IPrscriptionauditopinionService;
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
 * @Description: 处方审核意见维护
 * @Author: zeroy-cloud
 * @Date:   2021-07-12
 * @Version: V1.0
 */
@Api(tags="处方审核意见维护")
@RestController
@RequestMapping("/prscriptionauditopinion/prscriptionauditopinion")
@Slf4j
public class PrscriptionauditopinionController extends JeecgController<Prscriptionauditopinion, IPrscriptionauditopinionService> {
	@Autowired
	private IPrscriptionauditopinionService prscriptionauditopinionService;
	
	/**
	 * 分页列表查询
	 *
	 * @param prscriptionauditopinion
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "处方审核意见维护-分页列表查询")
	@ApiOperation(value="处方审核意见维护-分页列表查询", notes="处方审核意见维护-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(Prscriptionauditopinion prscriptionauditopinion,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<Prscriptionauditopinion> queryWrapper = new QueryWrapper<>();
		Page<Prscriptionauditopinion> page = new Page<>(pageNo, pageSize);
		IPage<Prscriptionauditopinion> pageList = prscriptionauditopinionService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param prscriptionauditopinion
	 * @return
	 */
	@AutoLog(value = "处方审核意见维护-添加")
	@ApiOperation(value="处方审核意见维护-添加", notes="处方审核意见维护-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody Prscriptionauditopinion prscriptionauditopinion) {
		prscriptionauditopinion.setSysOrgCode("A01A05");
		prscriptionauditopinionService.save(prscriptionauditopinion);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param prscriptionauditopinion
	 * @return
	 */
	@AutoLog(value = "处方审核意见维护-编辑")
	@ApiOperation(value="处方审核意见维护-编辑", notes="处方审核意见维护-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody Prscriptionauditopinion prscriptionauditopinion) {
		prscriptionauditopinionService.updateById(prscriptionauditopinion);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "处方审核意见维护-通过id删除")
	@ApiOperation(value="处方审核意见维护-通过id删除", notes="处方审核意见维护-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		prscriptionauditopinionService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "处方审核意见维护-批量删除")
	@ApiOperation(value="处方审核意见维护-批量删除", notes="处方审核意见维护-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.prscriptionauditopinionService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "处方审核意见维护-通过id查询")
	@ApiOperation(value="处方审核意见维护-通过id查询", notes="处方审核意见维护-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		Prscriptionauditopinion prscriptionauditopinion = prscriptionauditopinionService.getById(id);
		if(prscriptionauditopinion==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(prscriptionauditopinion);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param prscriptionauditopinion
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, Prscriptionauditopinion prscriptionauditopinion) {
        return super.exportXls(request, prscriptionauditopinion, Prscriptionauditopinion.class, "处方审核意见维护");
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
        return super.importExcel(request, response, Prscriptionauditopinion.class);
    }

}
