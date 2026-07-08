package com.zeroy.huamei.hospital.express.controller;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.common.JDUtil;
import com.zeroy.huamei.hospital.express.entity.ExpressConfig;
import com.zeroy.huamei.hospital.express.service.ExpressConfigServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;

@Api(tags = "快递配置")
@RestController
@RequestMapping("/expressConfig")
@RequiredArgsConstructor
@Slf4j
public class ExpressConfigController {

    @Value("${jd.auth-host}")
    private String jdAuthHost;

    private final ExpressConfigServiceImpl expressConfigService;

    @AutoLog(value = "快递配置-分页列表查询")
    @ApiOperation(value = "快递配置-分页列表查询", notes = "快递配置-分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(@RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo, @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize, HttpServletRequest req) {
        Page<ExpressConfig> page = new Page<>(pageNo, pageSize);
        IPage<ExpressConfig> pageList = expressConfigService.page(page);
        return Result.OK(pageList);
    }

    @AutoLog(value = "快递配置-添加")
    @ApiOperation(value = "快递配置-添加", notes = "快递配置-添加")
    @PostMapping(value = "/add")
    public Result<?> add(@RequestBody ExpressConfig expressConfig) {
        expressConfigService.save(expressConfig);
        return Result.OK("添加成功！");
    }

    @AutoLog(value = "快递配置-编辑")
    @ApiOperation(value = "快递配置-编辑", notes = "快递配置-编辑")
    @PutMapping(value = "/edit")
    public Result<?> edit(@RequestBody ExpressConfig expressConfig) {
        expressConfigService.updateById(expressConfig);
        return Result.OK("编辑成功!");
    }

    @AutoLog(value = "快递配置-通过id删除")
    @ApiOperation(value = "快递配置-通过id删除", notes = "快递配置-通过id删除")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam("id") Long id) {
        expressConfigService.removeById(id);
        return Result.OK("删除成功!");
    }

    @AutoLog(value = "快递配置-通过id查询")
    @ApiOperation(value = "快递配置-通过id查询", notes = "快递配置-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam("id") Long id) {
        ExpressConfig expressConfig = expressConfigService.getById(id);
        if (expressConfig == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(expressConfig);
    }


    /**
     * 获取京东授权后回调页面。通过回传的code和state换取token
     * https://cloud.jdl.com/#/devSupport/53392
     */
    @GetMapping(value = "/jdToken")
    public String jdToken(@RequestParam("code") String code, @RequestParam(name = "state", required = false) String state) {
        log.info("JD call back");
        log.info("code = " + code);
        log.info("state = " + state);

        String url = jdAuthHost + "/oauth/token?code=" + code + "&client_secret=" + JDUtil.APP_SECRET + "&client_id=" + JDUtil.APP_KEY;
        String responseStr = HttpUtil.get(url);
        log.info("JD call back get : " + responseStr);
        if (responseStr == null) {
            return "获取token失败";
        }
        JSONObject response = JSONObject.parseObject(responseStr);
        if (!response.containsKey("accessToken") || !response.containsKey("refreshToken")) {
            return response.getString("msg");
        }
        Date accessExpire = response.getDate("accessExpire");
        String accessToken = response.getString("accessToken");
        Date refreshExpire = response.getDate("refreshExpire");
        String refreshToken = response.getString("refreshToken");

        log.info("111");
        log.info(accessToken);
        log.info(refreshToken);
        log.info("222");

        LambdaUpdateWrapper<ExpressConfig> updateWrapper = new LambdaUpdateWrapper<ExpressConfig>()
                .eq(ExpressConfig::getType, ExpressConfig.TYPE_JD)
                .set(ExpressConfig::getAccessToken, accessToken)
                .set(ExpressConfig::getAccessExpire, accessExpire)
                .set(ExpressConfig::getRefreshToken, refreshToken)
                .set(ExpressConfig::getRefreshExpire, refreshExpire);
        expressConfigService.update(updateWrapper);

        log.info(response.toJSONString());
        return "获取成功，请刷新快递配置页查看token";
    }
}
