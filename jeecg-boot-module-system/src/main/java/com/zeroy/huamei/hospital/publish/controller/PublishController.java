package com.zeroy.huamei.hospital.publish.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.common.FileUtil;
import com.zeroy.huamei.hospital.publish.entity.Publish;
import com.zeroy.huamei.hospital.publish.req.PublishReq;
import com.zeroy.huamei.hospital.publish.service.IPublishService;
import com.zeroy.huamei.hospital.zeroyUserinfo.bo.ZeroyUserinfoBO;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;

/**
 * @Description: 医院动态
 * @Author: zeroy-cloud
 * @Date:   2021-07-13
 * @Version: V1.0
 */
@Api(tags="医院动态")
@RestController
@RequestMapping("/publish")
@Slf4j
public class PublishController extends JeecgController<Publish, IPublishService> {
	@Autowired
	private IPublishService publishService;

	@Autowired
	private IZeroyUserinfoService zeroyUserinfoService;

	 @Value("${jeecg.path.publish}")
	 private String publishPath;

	 @Value("${jeecg.path.website}")
	 private String website;

	/**
	 * 分页列表查询
	 *
	 * @param publish
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "医院动态-分页列表查询")
	@ApiOperation(value="医院动态-分页列表查询", notes="医院动态-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(PublishReq publishReq,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize) {
//		QueryWrapper<Publish> queryWrapper = QueryGenerator.initQueryWrapper(publish, req.getParameterMap());
		QueryWrapper<Publish> queryWrapper = new QueryWrapper<>();
		if(null != publishReq.getType()){
			queryWrapper.eq("type", publishReq.getType());
		}
		if(null != publishReq.getTitle() && !publishReq.getTitle().equals("**")){
			String title = StrUtil.replace(publishReq.getTitle(), "*", "");
			queryWrapper.like("title", title);
		}

		try {
			ZeroyUserinfoBO user = zeroyUserinfoService.getUserInfoBySystemId();
			if(!user.checkSystemAdmin()) {
				queryWrapper.eq("institution_id", user.getInstitutionId());
			}
		} catch (Exception e) {
			log.error(e.getMessage());
			return Result.error("查询异常");
		}
		Page<Publish> page = new Page<>(pageNo, pageSize);
		IPage<Publish> pageList = publishService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param publish
	 * @return
	 */
	@AutoLog(value = "医院动态-添加")
	@ApiOperation(value="医院动态-添加", notes="医院动态-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody Publish publish) {
		ZeroyUserinfoBO user;
		try {
			user = zeroyUserinfoService.getUserInfoBySystemId();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			log.error(e.getMessage());
			return Result.error("添加失败");
		}

		publish.setInstitutionId(user.getInstitutionId()); //添加当前用户所属医院id
		//发布状态才保存静态文件
         if(null!=publish.getStatus() && publish.getStatus().intValue()==1) {
     		//保存静态文件
    		 String htmlhead = "<!DOCTYPE html><html xmlns='http://www.w3.org/1999/xhtml'><head runat='server'>"+
                     "<meta http-equiv='Content-Type' content='text/html; charset=utf-8' />"+
                     "<meta content='width=device-width,initial-scale=1,user-scalable=no' name='viewport' /></head><body>";
             String htmlfoot = "</body></html>";
             String content = publish.getContent();////接收到的HTML数据
             String data = htmlhead + content + htmlfoot;
             String filename = System.currentTimeMillis()+".html";
             String filePath = publishPath+filename;
             String fileUrl = website+filename;
             FileUtil.SaveFileAs(data, filePath);
             publish.setHtmlUrl(fileUrl);

         }
         publishService.save(publish);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param publish
	 * @return
	 */
	@AutoLog(value = "医院动态-编辑")
	@ApiOperation(value="医院动态-编辑", notes="医院动态-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody Publish publish) {
		//发布状态才保存静态文件
        if(null!=publish.getStatus() && publish.getStatus().intValue()==1) {
    		//保存静态文件
   		 String htmlhead = "<!DOCTYPE html><html xmlns='http://www.w3.org/1999/xhtml'><head runat='server'>"+
                   "<meta http-equiv='Content-Type' content='text/html; charset=utf-8' />"+
                   "<meta content='width=device-width,initial-scale=1,user-scalable=no' name='viewport' /></head><body>";
           String htmlfoot = "</body></html>";
           String content = publish.getContent();////接收到的HTML数据
           String data = htmlhead + content + htmlfoot;
    	   String filename;
    	   String fileUrl;
           if(StringUtils.isBlank(publish.getHtmlUrl())) {
        	   filename = System.currentTimeMillis()+".html";
               fileUrl =website+filename;
               publish.setHtmlUrl(fileUrl);
           }else {
        	   filename = cn.hutool.core.io.FileUtil.getName(publish.getHtmlUrl());
           }

           String filePath = publishPath+filename;
           FileUtil.SaveFileAs(data, filePath);
        }

		publishService.updateById(publish);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "医院动态-通过id删除")
	@ApiOperation(value="医院动态-通过id删除", notes="医院动态-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		publishService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "医院动态-批量删除")
	@ApiOperation(value="医院动态-批量删除", notes="医院动态-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.publishService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "医院动态-通过id查询")
	@ApiOperation(value="医院动态-通过id查询", notes="医院动态-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		Publish publish = publishService.getById(id);
		if(publish==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(publish);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param publish
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, Publish publish) {
        return super.exportXls(request, publish, Publish.class, "医院动态");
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
        return super.importExcel(request, response, Publish.class);
    }



	/**
	 * 获取医院动态等
	 * @param type
	 * @param hospitalId
	 * @return
	 */
	@GetMapping("/getPublishList")
	public Result<?> getPublishList(@RequestParam("type") String type,
									@RequestParam("hospitalId") Long hospitalId,
									@RequestParam(value = "page",defaultValue = "1") Integer page,
									@RequestParam(value = "pageSize",defaultValue = "10") Integer pageSize){
		return Result.OK(publishService.getPublishList(hospitalId, type, page, pageSize));
	}

}
