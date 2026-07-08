package com.zeroy.huamei.hospital.suggestions.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.suggestions.entity.Suggestions;
import com.zeroy.huamei.hospital.suggestions.req.SuggestionsReq;
import com.zeroy.huamei.hospital.suggestions.service.ISuggestionsService;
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
 * @Description: 用户意见
 * @Author: zeroy-cloud
 * @Date: 2022-03-28
 * @Version: V1.0
 */
@Api(tags = "用户意见")
@RestController
@RequestMapping("/suggestions/suggestions")
@Slf4j
public class SuggestionsController extends JeecgController<Suggestions, ISuggestionsService> {
    @Autowired
    private ISuggestionsService suggestionsService;

    /**
     * 分页列表查询
     *
     * @param suggestions
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "用户意见-分页列表查询")
    @ApiOperation(value = "用户意见-分页列表查询", notes = "用户意见-分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(SuggestionsReq suggestions, @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo, @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
//        QueryWrapper<Suggestions> queryWrapper = QueryGenerator.initQueryWrapper(suggestions, req.getParameterMap());
        QueryWrapper<Suggestions> queryWrapper = new QueryWrapper<>();
        if(null != suggestions.getName()){
            queryWrapper.like("name", suggestions.getName());
        }
        if(null != suggestions.getPhone()){
            queryWrapper.like("phone", suggestions.getPhone());
        }

        Page<Suggestions> page = new Page<Suggestions>(pageNo, pageSize);

        if (queryWrapper.getExpression().getOrderBy().size() > 0)
            queryWrapper.getExpression().getOrderBy().remove(0); //去掉createtime排序
        queryWrapper.orderByDesc("CREATTIME");

        IPage<Suggestions> pageList = suggestionsService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 添加
     *
     * @param suggestions
     * @return
     */
    @AutoLog(value = "用户意见-添加")
    @ApiOperation(value = "用户意见-添加", notes = "用户意见-添加")
    @PostMapping(value = "/add")
    public Result<?> add(@RequestBody Suggestions suggestions) {
        suggestionsService.save(suggestions);
        return Result.OK("添加成功！");
    }

    /**
     * 编辑
     *
     * @param suggestions
     * @return
     */
    @AutoLog(value = "用户意见-编辑")
    @ApiOperation(value = "用户意见-编辑", notes = "用户意见-编辑")
    @PutMapping(value = "/edit")
    public Result<?> edit(@RequestBody Suggestions suggestions) {
        suggestionsService.updateById(suggestions);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "用户意见-通过id删除")
    @ApiOperation(value = "用户意见-通过id删除", notes = "用户意见-通过id删除")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam(name = "id", required = true) String id) {
        suggestionsService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "用户意见-批量删除")
    @ApiOperation(value = "用户意见-批量删除", notes = "用户意见-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    public Result<?> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.suggestionsService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "用户意见-通过id查询")
    @ApiOperation(value = "用户意见-通过id查询", notes = "用户意见-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id", required = true) String id) {
        Suggestions suggestions = suggestionsService.getById(id);
        if (suggestions == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(suggestions);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param suggestions
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, Suggestions suggestions) {
        return super.exportXls(request, suggestions, Suggestions.class, "用户意见");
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
        return super.importExcel(request, response, Suggestions.class);
    }

}
