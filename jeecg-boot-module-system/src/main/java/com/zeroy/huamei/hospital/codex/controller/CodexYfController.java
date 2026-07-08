package com.zeroy.huamei.hospital.codex.controller;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeroy.huamei.hospital.codex.entity.CodexYf;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import com.zeroy.huamei.hospital.codex.req.CodexQueryReq;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseService;
import com.zeroy.huamei.hospital.codex.service.ICodexYfService;
import com.zeroy.huamei.hospital.codex.utils.CodexUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.Date;
import java.util.UUID;

/**
 * @Description: 益丰药品信息表
 * @Author: qyw
 * @Date: 2024-11-11
 */
@Api(tags = "益丰药品维护")
@RestController
@RequestMapping("/codexYf")
@Slf4j
@AllArgsConstructor
public class CodexYfController {

    private final ICodexYfService codexYfService;
    private final ICodexBaseService codexBaseService;
    private final CodexUtils codexUtils;

    /**
     * 分页列表查询
     */
    @AutoLog(value = "药品维护-分页列表查询")
    @ApiOperation(value = "药品维护-分页列表查询", notes = "药品维护-分页列表查询")
    @GetMapping(value = "/list/{menuId}")
    public Result<?> queryPageList(@PathVariable("menuId") Integer menuId, CodexQueryReq codexQueryReq) {
        CodexQuery codexQuery = new CodexQuery();
        BeanUtil.copyProperties(codexQueryReq,codexQuery);
        IPage<CodexYf> pageList = codexYfService.queryPageYfList(codexQuery);
        return Result.OK(pageList);
    }


    /**
     * 通过excel导入数据
     */
    @PostMapping("/importExcel/{menuId}")
    public Result<?> importExcel(@PathVariable("menuId") Integer menuId, MultipartFile file) {
        return codexYfService.importExcel(file, menuId);
    }

}
