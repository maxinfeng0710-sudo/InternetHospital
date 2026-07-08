package com.zeroy.huamei.hospital.jiuzt.express.controller;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.jiuzt.express.req.JiuztExpressStatusVOReq;
import com.zeroy.huamei.hospital.jiuzt.express.service.IJiuztExpressService;
import com.zeroy.huamei.hospital.jiuzt.express.vo.JiuztExpressStatusVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.springframework.web.bind.annotation.*;

/**
 * @Description: 九州通物流信息
 * @Author: lty
 * @Date: 2023-02-06
 */
@Api(tags = "九州通物流信息")
@RestController
@RequestMapping("/jiuztExpress")
@Slf4j
@AllArgsConstructor
public class JiuztExpressController {

    private final IJiuztExpressService jiuztExpressService;

    /**
     * 分页列表查询
     */
    @AutoLog(value = "九州通物流信息-分页列表查询")
    @ApiOperation(value = "九州通物流信息-分页列表查询", notes = "九州通物流信息-分页列表查询")
    @GetMapping(value = "/statusList")
    public Result<?> statusList(JiuztExpressStatusVOReq jiuztExpressStatusVOReq,
                                @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Page<JiuztExpressStatusVO> page = new Page<>(pageNo, pageSize);
        JiuztExpressStatusVO vo = new JiuztExpressStatusVO();
        BeanUtil.copyProperties(jiuztExpressStatusVOReq, vo);
        IPage<JiuztExpressStatusVO> pageList = jiuztExpressService.pageStatus(page, vo.getStatus());
        return Result.OK(pageList);
    }

    /**
     * 状态切换
     */
    @AutoLog(value = "九州通物流信息-状态切换")
    @ApiOperation(value = "九州通物流信息-状态切换", notes = "九州通物流信息-状态切换")
    @PostMapping(value = "/changeStatus")
    public Result<?> changeStatus(@RequestBody JiuztExpressStatusVO vo) {
        boolean result = jiuztExpressService.changeStatus(vo.getExpressId());
        if (result) {
            return Result.OK();
        }
        return Result.error("状态切换失败");
    }


}
