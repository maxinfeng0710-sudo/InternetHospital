package com.zeroy.huamei.shop.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.shop.entity.WeibaoKeyword;
import com.zeroy.huamei.shop.service.IWeibaoKeywordService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

/**
 * @Description: 微保商城
 * @Author: lty
 * @Date: 2024-08-01
 */
@Api(tags = "微保商城")
@RestController
@RequestMapping("/codexWeibaoShop")
@Slf4j
@AllArgsConstructor
public class CodexWeibaoShopController {

    private final IWeibaoKeywordService weibaoKeywordService;

    /**
     * 分页列表查询微保关键词
     */
    @AutoLog(value = "分页列表查询微保关键词")
    @ApiOperation(value="分页列表查询微保关键词", notes="分页列表查询微保关键词")
    @GetMapping(value = "/keyword/list")
    public Result<?> queryPageList(@RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                                   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize) {
        Page<WeibaoKeyword> page = new Page<>(pageNo, pageSize);
        IPage<WeibaoKeyword> pageList = weibaoKeywordService.page(page);
        return Result.OK(pageList);
    }

    /**
     * 新增微保关键词
     */
    @AutoLog(value = "新增微保关键词")
    @ApiOperation(value = "新增微保关键词", notes = "新增微保关键词")
    @PostMapping(value = "/keyword/add")
    public Result<?> listShops(@RequestBody WeibaoKeyword keyword) throws Exception {
        keyword.setCreateTime(new Date());
        weibaoKeywordService.save(keyword);
        return Result.OK("添加成功！");
    }

    /**
     * 删除微保关键词
     */
    @AutoLog(value = "删除微保关键词")
    @ApiOperation(value="删除微保关键词", notes="删除微保关键词")
    @DeleteMapping(value = "/keyword/delete")
    public Result<?> delete(@RequestParam("id") String id) {
        weibaoKeywordService.removeById(id);
        return Result.OK("删除成功!");
    }

}
