package com.zeroy.huamei.hospital.codex.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeroy.huamei.hospital.codex.entity.CodexJiuzt;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import com.zeroy.huamei.hospital.codex.service.ICodexJiuztService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

/**
 * @Description: 九州通药品维护
 * @Author: lty
 * @Date: 2022-09-13
 */
@Api(tags = "九州通药品维护")
@RestController
@RequestMapping("/codexJiuzt")
@Slf4j
@AllArgsConstructor
public class CodexJiuztController extends JeecgController<CodexJiuzt, ICodexJiuztService> {

    private final ICodexJiuztService codexJiuztService;

    /**
     * 分页列表查询
     */
    @AutoLog(value = "药品维护-分页列表查询")
    @ApiOperation(value = "药品维护-分页列表查询", notes = "药品维护-分页列表查询")
    @GetMapping(value = "/list/{menuId}")
    public Result<?> queryPageList(@PathVariable("menuId") Integer menuId, CodexQuery codexJiuzt) {
        codexJiuzt.setMenuId(menuId);
        IPage<CodexJiuzt> pageList = codexJiuztService.queryPageList(codexJiuzt);
        return Result.OK(pageList);
    }

    /**
     * 导出excel
     */
    @RequestMapping(value = "/exportXls/{menuId}")
    public ModelAndView exportXls(@PathVariable("menuId") Integer menuId, CodexQuery codexJiuzt) {
        codexJiuzt.setMenuId(menuId);
        return codexJiuztService.exportXls(codexJiuzt, "九州通药品");
    }

    /**
     * 通过excel导入数据
     */
    @RequestMapping(value = "/importExcel/{menuId}", method = RequestMethod.POST)
    public Result<?> importExcel(@PathVariable("menuId") Integer menuId, MultipartFile file) {
        return codexJiuztService.importExcel(file, menuId);
    }

    /**
     * 通过excel发起标品同步
     */
    @RequestMapping(value = "/syncExcel/{menuId}", method = RequestMethod.POST)
    public Result<?> syncExcel(@PathVariable("menuId") Integer menuId, MultipartFile file) {
        return codexJiuztService.syncExcel(file, menuId);
    }

}
