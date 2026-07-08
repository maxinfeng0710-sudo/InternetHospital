package com.zeroy.huamei.hospital.guanWang.controller;

import com.zeroy.huamei.hospital.guanWang.entity.GuanWangPayOrder;
import com.zeroy.huamei.hospital.guanWang.service.GuangWangPayService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@Api(tags = "官网支付")
@RestController
@RequestMapping("/guanWang/pay")
@Slf4j
public class GuanWangPayOrderController extends JeecgController<GuanWangPayOrder, GuangWangPayService> {



}
