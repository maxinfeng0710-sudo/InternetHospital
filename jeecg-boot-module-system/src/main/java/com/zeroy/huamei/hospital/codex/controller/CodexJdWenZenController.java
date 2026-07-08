package com.zeroy.huamei.hospital.codex.controller;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeroy.huamei.hospital.codex.entity.CodexJingDongWz;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import com.zeroy.huamei.hospital.codex.req.CodexQueryReq;
import com.zeroy.huamei.hospital.codex.service.ICodexJingDongWzService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.springframework.web.bind.annotation.*;

/**
 * @Description: 京东问诊药品信息表
 * @Author: qyw
 * @Date: 2024-03-11
 */
@Api(tags = "京东问诊药品信息表")
@RestController
@RequestMapping("/codexJingDongWenZhen")
@Slf4j
@AllArgsConstructor
public class CodexJdWenZenController {

    private final ICodexJingDongWzService codexJingDongWzService;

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
        IPage<CodexJingDongWz> pageList = codexJingDongWzService.queryPageList(cQuery);
        return Result.OK(pageList);
    }
}
