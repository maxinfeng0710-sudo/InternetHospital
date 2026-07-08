package com.zeroy.huamei.hospital.codex.controller;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeroy.huamei.hospital.codex.entity.CodexDingDang;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import com.zeroy.huamei.hospital.codex.req.CodexQueryReq;
import com.zeroy.huamei.hospital.codex.service.ICodexDingDangService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.springframework.web.bind.annotation.*;

/**
 * @Description: 叮当药品信息表
 * @Author: qyw
 * @Date: 2026-04-2
 */
@Api(tags = "叮当药品维护")
@RestController
@RequestMapping("/codexDingDang")
@Slf4j
@AllArgsConstructor
public class CodexDingDangController {

    private final ICodexDingDangService iCodexDingDangService;

    /**
     * 分页列表查询
     */
    @AutoLog(value = "药品维护-分页列表查询")
    @ApiOperation(value = "药品维护-分页列表查询", notes = "药品维护-分页列表查询")
    @GetMapping(value = "/list/{menuId}")
    public Result<?> queryPageList(@PathVariable("menuId") Integer menuId, CodexQueryReq codexQuery) {
        CodexQuery cQuery = new CodexQuery();
        BeanUtil.copyProperties(codexQuery, cQuery);
        cQuery.setMenuId(menuId);
        IPage<CodexDingDang> pageList = iCodexDingDangService.queryPageList(cQuery);
        return Result.OK(pageList);
    }
}
