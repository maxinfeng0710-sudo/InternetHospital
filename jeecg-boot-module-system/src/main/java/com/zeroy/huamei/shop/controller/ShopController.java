package com.zeroy.huamei.shop.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeroy.huamei.shop.service.IShopService;
import com.zeroy.huamei.shop.vo.ShopPharmacyVO;
import com.zeroy.huamei.shop.vo.ShopVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.util.JwtUtil;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * @Description: 商城通用公用
 * @Author: lty
 * @Date: 2024-08-01
 */
@Api(tags = "商城通用公用")
@RestController
@RequestMapping("/shop")
@Slf4j
@AllArgsConstructor
public class ShopController {

    private final IShopService shopService;

    /**
     * 查询所有附近药房
     */
    @AutoLog(value = "查询所有附近药房")
    @ApiOperation(value = "查询所有附近药房", notes = "查询所有仟佰岁药品类别")
    @GetMapping(value = "/listShops")
    public Result<?> listShops(@RequestParam(value = "lng",required = false) String lng,
                               @RequestParam(value = "lat",required = false) String lat,
                               @RequestParam(value = "channelId") String channelId) throws Exception {
        List<ShopPharmacyVO> shops = shopService.listShops(lng, lat, channelId);
        return Result.OK(shops);
    }

    /**
     * 查询所有药品类别
     */
    @AutoLog(value = "查询所有药品类别")
    @ApiOperation(value = "查询所有药品类别", notes = "查询所有药品类别")
    @GetMapping(value = "/listTypes")
    public Result<?> listTypes(@RequestParam("channelId") String channelId,
                               @RequestParam("shopId") Long shopId,
                               @RequestParam(value = "merchantId", required = false) Long merchantId) {
        List<String> types = shopService.listTypes(channelId, shopId, merchantId);
        return Result.OK(types);
    }

    /**
     * 查询药品类别下的药品
     */
    @AutoLog(value = "查询药品类别下的药品")
    @ApiOperation(value = "查询药品类别下的药品", notes = "查询药品类别下的药品")
    @GetMapping(value = "/listByType")
    public Result<?> listByType(@RequestParam("channelId") String channelId,
                                @RequestParam("type") String type,
                                @RequestParam("shopId") Long shopId,
                                @RequestParam(value = "merchantId", required = false) Long merchantId,
                                @RequestParam(value = "pageNo",defaultValue = "1") Integer pageNo,
                                @RequestParam(value = "pageSize",defaultValue = "10") Integer pageSize) throws Exception {
        IPage<ShopVO> result = shopService.listByType(channelId, type, shopId, merchantId, pageNo, pageSize);
        return Result.OK(result);
    }

    /**
     * 获取用户的地址列表
     */
    @GetMapping(value = "/getMyAddress/order")
    public Result<?> getMyAddressByOrderId(@RequestParam("orderId") Integer orderId,
                                           HttpServletRequest req) throws Exception {
        String wechatId = JwtUtil.getUserNameByToken(req);
        return Result.OK(shopService.getMyAddressByOrderId(orderId, wechatId));
    }

    /**
     * 获取用户的地址列表
     */
    @GetMapping(value = "/getMyAddress/shop")
    public Result<?> getMyAddressByShopId(@RequestParam("shopId") Long shopId,
                                          @RequestParam(value = "merchantId", required = false) Long merchantId,
                                          HttpServletRequest req) throws Exception {
        String wechatId = JwtUtil.getUserNameByToken(req);
        return Result.OK(shopService.getMyAddressByShopId(shopId, merchantId, wechatId));
    }




}
