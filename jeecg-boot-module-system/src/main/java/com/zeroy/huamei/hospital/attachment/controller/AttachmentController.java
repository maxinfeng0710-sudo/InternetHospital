package com.zeroy.huamei.hospital.attachment.controller;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.attachment.entity.Attachment;
import com.zeroy.huamei.hospital.attachment.service.IAttachmentService;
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
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;

/**
 * @Description: 轮播图
 * @Author: zeroy-cloud
 * @Date: 2021-07-04
 * @Version: V1.0
 */
@Api(tags = "轮播图")
@RestController
@RequestMapping("/attachment")
@Slf4j
public class AttachmentController extends JeecgController<Attachment, IAttachmentService> {
    @Autowired
    private IAttachmentService attachmentService;
    @Autowired
    private IZeroyUserinfoService zeroyUserinfoService;

    /**
     * 分页列表查询
     *
     * @param attachment
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "轮播图-分页列表查询")
    @ApiOperation(value = "轮播图-分页列表查询", notes = "轮播图-分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(Attachment attachment, @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo, @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize, HttpServletRequest req) {
//        QueryWrapper<Attachment> queryWrapper = QueryGenerator.initQueryWrapper(attachment, req.getParameterMap());
        QueryWrapper<Attachment> queryWrapper = new QueryWrapper<>();
        try {
            ZeroyUserinfoBO user = zeroyUserinfoService.getUserInfoBySystemId();
            if (!user.checkSystemAdmin()) {
                queryWrapper.eq("hospital", user.getInstitutionId());
            }
        } catch (Exception e) {
            log.error(e.getMessage());
            return Result.error("查询异常");
        }
        Page<Attachment> page = new Page<>(pageNo, pageSize);
        IPage<Attachment> pageList = attachmentService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 添加
     *
     * @param attachment
     * @return
     */
    @AutoLog(value = "轮播图-添加")
    @ApiOperation(value = "轮播图-添加", notes = "轮播图-添加")
    @PostMapping(value = "/add")
    public Result<?> add(@RequestBody Attachment attachment) {
        ZeroyUserinfoBO user;
        try {
            user = zeroyUserinfoService.getUserInfoBySystemId();
        } catch (Exception e) {
            log.error(e.getMessage());
            return Result.error("添加失败");
        }
        attachment.setHospital(user.getInstitutionId());
        if (StrUtil.isNotEmpty(attachment.getFileContent())) {
            attachment.setFileExtend(FileUtil.getSuffix(attachment.getFileContent()));
            attachment.setFileName(FileUtil.getName(attachment.getFileContent()));
        }
        attachmentService.save(attachment);
        return Result.OK("添加成功！");
    }

    /**
     * 编辑
     *
     * @param attachment
     * @return
     */
    @AutoLog(value = "轮播图-编辑")
    @ApiOperation(value = "轮播图-编辑", notes = "轮播图-编辑")
    @PutMapping(value = "/edit")
    public Result<?> edit(@RequestBody Attachment attachment) {
        attachmentService.updateById(attachment);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "轮播图-通过id删除")
    @ApiOperation(value = "轮播图-通过id删除", notes = "轮播图-通过id删除")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam(name = "id") String id) {
        attachmentService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "轮播图-批量删除")
    @ApiOperation(value = "轮播图-批量删除", notes = "轮播图-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    public Result<?> deleteBatch(@RequestParam(name = "ids") String ids) {
        this.attachmentService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "轮播图-通过id查询")
    @ApiOperation(value = "轮播图-通过id查询", notes = "轮播图-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id") String id) {
        Attachment attachment = attachmentService.getById(id);
        if (attachment == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(attachment);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param attachment
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, Attachment attachment) {
        return super.exportXls(request, attachment, Attachment.class, "轮播图");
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
        return super.importExcel(request, response, Attachment.class);
    }

    @AutoLog(value = "轮播图-患者小程序")
    @ApiOperation(value = "轮播图-患者小程序", notes = "轮播图-患者小程序")
    @GetMapping(value = "/getCarouselList")
    public Result<?> getCarouselList(@RequestParam(name = "hospital") Long hospital) {
        return Result.OK(this.attachmentService.list(new LambdaQueryWrapper<Attachment>().eq(Attachment::getHospital, hospital).orderByAsc(Attachment::getSort)));
    }

}
