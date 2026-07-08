package com.zeroy.huamei.hospital.zeroyDrugControl.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.zeroyDrugControl.entity.ZeroyDrugControl;
import com.zeroy.huamei.hospital.zeroyDrugControl.service.IZeroyDrugControlService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * @Description: 药品管制表
 * @Author: zeroy-cloud
 * @Date:   2024-10-15
 * @Version: V1.0
 */
@Api(tags="药品管制表")
@RestController
@RequestMapping("/zeroyDrugControl/zeroyDrugControl")
@Slf4j
@RequiredArgsConstructor
public class ZeroyDrugControlController extends JeecgController<ZeroyDrugControl, IZeroyDrugControlService> {

    private final IZeroyDrugControlService zeroyDrugControlService;

    /**
     * 分页列表查询
     *
     * @param zeroyDrugControl
     * @param pageNo
     * @param pageSize
     * @return
     */
    @AutoLog(value = "药品管制表-分页列表查询")
    @ApiOperation(value="药品管制表-分页列表查询", notes="药品管制表-分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(ZeroyDrugControl zeroyDrugControl,
                                   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                                   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize) {
        QueryWrapper<ZeroyDrugControl> queryWrapper = new QueryWrapper<>();
        if(StringUtils.isNotBlank(zeroyDrugControl.getProductName())){
            queryWrapper.eq("product_name", zeroyDrugControl.getProductName());
        }
        Page<ZeroyDrugControl> page = new Page<>(pageNo, pageSize);
        IPage<ZeroyDrugControl> pageList = zeroyDrugControlService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     *   添加
     * @param zeroyDrugControl
     * @return
     */
    @AutoLog(value = "药品管制表-添加")
    @ApiOperation(value="药品管制表-添加", notes="药品管制表-添加")
    @PostMapping(value = "/add")
    public Result<?> add(@RequestBody ZeroyDrugControl zeroyDrugControl) {
        zeroyDrugControlService.save(zeroyDrugControl);
        return Result.OK("添加成功！");
    }

    /**
     *  编辑
     *
     * @param zeroyDrugControl
     * @return
     */
    @AutoLog(value = "药品管制表-编辑")
    @ApiOperation(value="药品管制表-编辑", notes="药品管制表-编辑")
    @PutMapping(value = "/edit")
    public Result<?> edit(@RequestBody ZeroyDrugControl zeroyDrugControl) {
        zeroyDrugControlService.updateById(zeroyDrugControl);
        return Result.OK("编辑成功!");
    }

    /**
     *   通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "药品管制表-通过id删除")
    @ApiOperation(value="药品管制表-通过id删除", notes="药品管制表-通过id删除")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam(name="id",required=true) String id) {
        zeroyDrugControlService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @AutoLog(value = "药品管制表-通过id查询")
    @ApiOperation(value="药品管制表-通过id查询", notes="药品管制表-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
        ZeroyDrugControl zeroyDrugControl = zeroyDrugControlService.getById(id);
        if(zeroyDrugControl==null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(zeroyDrugControl);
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
        return super.importExcelNew(request, response, ZeroyDrugControl.class);
    }
}
