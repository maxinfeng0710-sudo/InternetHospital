package com.zeroy.huamei.hospital.quoteinterrogation.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.common.service.QuoteInterrogationService;
import com.zeroy.huamei.hospital.doctor.entity.SubmitCase;
import com.zeroy.huamei.hospital.doctor.service.DoctorService;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.AnswerInfo;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogationPicture;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IAnswerInfoService;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationPictureService;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationService;
import com.zeroy.huamei.hospital.quoteinterrogation.vo.QuoteInterrogationPageVO;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.ZeroyDoctor;
import com.zeroy.huamei.hospital.zeroyUserinfo.bo.ZeroyUserinfoBO;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.ZeroyUserinfo;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.RedisUtil;
import org.jeecg.common.util.oConvertUtils;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Description: 健康咨询
 * @Author: jeecg-boot
 * @Date: 2021-07-14
 * @Version: V1.0
 */
@Api(tags = "健康咨询")
@RestController
@RequestMapping("/quoteInterrogation")
@Slf4j
public class QuoteinterrogationController {
    @Autowired
    private IQuoteInterrogationService quoteinterrogationService;
    @Autowired
    private IAnswerInfoService answerinfoService;
    @Autowired
    private IQuoteInterrogationPictureService quoteinterrogationpictureService;
    @Autowired
    private IZeroyUserinfoService zeroyUserinfoService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private QuoteInterrogationService quoteInterrogationService;
    @Autowired
    private DoctorService doctorService;
    /**
     * 分页列表查询
     *
     * @param quoteinterrogation
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "健康咨询-分页列表查询")
    @ApiOperation(value="健康咨询-分页列表查询", notes="健康咨询-分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(QuoteInterrogation quoteinterrogation,
    							   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
    							   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
    							   HttpServletRequest req) {
//    	QueryWrapper<QuoteInterrogation> queryWrapper = QueryGenerator.initQueryWrapper(quoteinterrogation, req.getParameterMap());
        QueryWrapper<QuoteInterrogation> queryWrapper = new QueryWrapper<>();
        if(queryWrapper.getExpression().getOrderBy().size()>0)queryWrapper.getExpression().getOrderBy().remove(0); //去掉createtime排序

    	try {
    		ZeroyUserinfoBO user = zeroyUserinfoService.getUserInfoBySystemId();
    		if(!user.checkSystemAdmin()) {
                // 问诊不属于医院
    			//queryWrapper.eq("A.sys_org_code", user.getSysOrgCode());
    		}
    	} catch (Exception e) {
    		log.error(e.getMessage());
    		return Result.error("查询异常");
    	}

    	queryWrapper.eq("A.interrogation_type", 0);
    	String[] names = req.getParameterMap().get("name");
    	if(null!=names && names.length>0) {
    		queryWrapper.like("B.NAME", names[0]);
    	}
    	Page<QuoteInterrogation> page = new Page<>(pageNo, pageSize);
    	IPage<QuoteInterrogation> pageList = quoteinterrogationService.newPage(page, queryWrapper);
    	return Result.OK(pageList);
    }

    @GetMapping(value = "/page")
    public Result<?> queryList(QuoteInterrogation quoteinterrogation, @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo, @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize, HttpServletRequest req) {
//        QueryWrapper<QuoteInterrogation> queryWrapper = QueryGenerator.initQueryWrapper(quoteinterrogation, req.getParameterMap());
        QueryWrapper<QuoteInterrogation> queryWrapper = new QueryWrapper<>();

        Page<QuoteInterrogation> page = new Page<QuoteInterrogation>(pageNo, pageSize);
        IPage<QuoteInterrogation> pageList = quoteinterrogationService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    ///**
    // *   添加
    // *
    // * @param quoteinterrogationPage
    // * @return
    // */
    //@AutoLog(value = "健康咨询-添加")
    //@ApiOperation(value="健康咨询-添加", notes="健康咨询-添加")
    //@PostMapping(value = "/add")
    //public Result<?> add(@RequestBody QuoteinterrogationPage quoteinterrogationPage) {
    //	QuoteInterrogation quoteinterrogation = new QuoteInterrogation();
    //	BeanUtils.copyProperties(quoteinterrogationPage, quoteinterrogation);
    //	try {
    //		quoteinterrogationService.updateMain(quoteinterrogation, quoteinterrogationPage.getAnswerinfoList(),quoteinterrogationPage.getQuoteinterrogationpictureList());
    //	} catch (Exception e) {
    //		// TODO Auto-generated catch block
    //		e.printStackTrace();
    //		return Result.error(e.getMessage());
    //	}
    //	return Result.OK("添加成功！");
    //}

    ///**
    // *  编辑
    // *
    // * @param quoteinterrogationPage
    // * @return
    // */
    //@AutoLog(value = "健康咨询-编辑")
    //@ApiOperation(value="健康咨询-编辑", notes="健康咨询-编辑")
    //@PutMapping(value = "/edit")
    //public Result<?> edit(@RequestBody QuoteinterrogationPage quoteinterrogationPage) {
    //	QuoteInterrogation quoteinterrogation = new QuoteInterrogation();
    //	BeanUtils.copyProperties(quoteinterrogationPage, quoteinterrogation);
    //	QuoteInterrogation quoteinterrogationEntity = quoteinterrogationService.getById(quoteinterrogation.getId());
    //	if(quoteinterrogationEntity==null) {
    //		return Result.error("未找到对应数据");
    //	}
    //	try {
    //		quoteinterrogationService.updateMain(quoteinterrogation, quoteinterrogationPage.getAnswerinfoList(),quoteinterrogationPage.getQuoteinterrogationpictureList());
    //	} catch (Exception e) {
    //		// TODO Auto-generated catch block
    //		e.printStackTrace();
    //		return Result.error(e.getMessage());
    //	}
    //	return Result.OK("编辑成功!");
    //}

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "健康咨询-通过id删除")
    @ApiOperation(value = "健康咨询-通过id删除", notes = "健康咨询-通过id删除")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam(name = "id", required = true) String id) {
        quoteinterrogationService.delMain(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "健康咨询-批量删除")
    @ApiOperation(value = "健康咨询-批量删除", notes = "健康咨询-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    public Result<?> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.quoteinterrogationService.delBatchMain(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功！");
    }

    //数维康药品病例提交
    @PostMapping(value = "/swkFYMedicalFileId")
    public Result<?> swkFYMedicalFileId(@RequestBody SubmitCase submitCase) throws Exception {
        if (null == submitCase.getInterrogationId()) {
            return Result.error("参数错误");
        }
        log.info("数维康非药品病例提交:{}",submitCase.getInterrogationId());
        String redisKey = "swkFYMedicalFileId" + submitCase.getInterrogationId();
        if (!redisUtil.getLock(redisKey, 600)) {
            return Result.error("该病例已提交，勿重复提交！");
        }
        log.info("数维康非药品病例提交加锁后:{}",submitCase.getInterrogationId());
        return quoteinterrogationService.getSWKMedicalFileId(submitCase.getInterrogationId());
    }
    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "健康咨询-通过id查询")
    @ApiOperation(value = "健康咨询-通过id查询", notes = "健康咨询-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id", required = true) String id) {
        QuoteInterrogation quoteinterrogation = quoteinterrogationService.getById(id);
        if (quoteinterrogation == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(quoteinterrogation);

    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "咨询回答通过主表ID查询")
    @ApiOperation(value = "咨询回答主表ID查询", notes = "咨询回答-通主表ID查询")
    @GetMapping(value = "/queryAnswerinfoByMainId")
    public Result<?> queryAnswerinfoListByMainId(@RequestParam(name = "id") Long id) {
        List<AnswerInfo> answerinfoList = answerinfoService.getByInterrogationId(id);
        return Result.OK(answerinfoList);
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "咨询图片通过主表ID查询")
    @ApiOperation(value = "咨询图片主表ID查询", notes = "咨询图片-通主表ID查询")
    @GetMapping(value = "/queryQuoteInterrogationPictureByMainId")
    public Result<?> queryQuoteInterrogationPictureByMainId(@RequestParam(name = "id") Long id) {
        List<QuoteInterrogationPicture> quoteInterrogationPictureList = quoteinterrogationpictureService.getByInterrogationId(id);
        return Result.OK(quoteInterrogationPictureList);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param quoteinterrogation
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, QuoteInterrogation quoteinterrogation) {
        // Step.1 组装查询条件查询数据
//        QueryWrapper<QuoteInterrogation> queryWrapper = QueryGenerator.initQueryWrapper(quoteinterrogation, request.getParameterMap());
        QueryWrapper<QuoteInterrogation> queryWrapper = new QueryWrapper<>();
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        //Step.2 获取导出数据
        List<QuoteInterrogation> queryList = quoteinterrogationService.list(queryWrapper);
        // 过滤选中数据
        String selections = request.getParameter("selections");
        List<QuoteInterrogation> quoteInterrogationList;
        if (oConvertUtils.isEmpty(selections)) {
            quoteInterrogationList = queryList;
        } else {
            List<String> selectionList = Arrays.asList(selections.split(","));
            quoteInterrogationList = queryList.stream().filter(item -> selectionList.contains(item.getId().toString())).collect(Collectors.toList());
        }

        // Step.3 组装pageList
        List<QuoteInterrogationPageVO> pageList = new ArrayList<>();
        for (QuoteInterrogation main : quoteInterrogationList) {
            QuoteInterrogationPageVO vo = new QuoteInterrogationPageVO();
            BeanUtils.copyProperties(main, vo);
            List<AnswerInfo> answerInfoList = answerinfoService.getByInterrogationId(main.getId());
            vo.setAnswerinfoList(answerInfoList);
            List<QuoteInterrogationPicture> quoteInterrogationPictureList = quoteinterrogationpictureService.getByInterrogationId(main.getId());
            vo.setQuoteinterrogationpictureList(quoteInterrogationPictureList);
            pageList.add(vo);
        }

        // Step.4 AutoPoi 导出Excel
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "健康咨询列表");
        mv.addObject(NormalExcelConstants.CLASS, QuoteInterrogationPageVO.class);
        mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("健康咨询数据", "导出人:" + sysUser.getRealname(), "健康咨询"));
        mv.addObject(NormalExcelConstants.DATA_LIST, pageList);
        return mv;
    }

}
