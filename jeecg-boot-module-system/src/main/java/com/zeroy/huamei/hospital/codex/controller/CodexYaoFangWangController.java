package com.zeroy.huamei.hospital.codex.controller;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeroy.huamei.hospital.codex.entity.CodexYaoFangWang;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import com.zeroy.huamei.hospital.codex.req.CodexQueryReq;
import com.zeroy.huamei.hospital.codex.service.ICodexYaoFangWangService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Description: 药房网药品信息表
 * @Author: qyw
 * @Date: 2026-03-16
 */
@Api(tags = "药房网药品信息表")
@RestController
@RequestMapping("/codexYaoFangWang")
@Slf4j
@AllArgsConstructor
public class CodexYaoFangWangController {

    private final ICodexYaoFangWangService codexYaoFangWangService;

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
        IPage<CodexYaoFangWang> pageList = codexYaoFangWangService.queryPageList(cQuery);
        return Result.OK(pageList);
    }
}
