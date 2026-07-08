package com.zeroy.huamei.hospital.address.controller;

import com.zeroy.huamei.hospital.address.entity.PersonAddressTmp;
import com.zeroy.huamei.hospital.address.service.IPersonAddressTmpService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Api(tags="用户地址")
@RestController
@RequestMapping("/addressTmp")
@RequiredArgsConstructor
@Slf4j
public class AddressTmpController {

    private final IPersonAddressTmpService personAddressTmpService;

   /**
    * 添加
    */
   @AutoLog(value = "用户临时地址-添加")
   @ApiOperation(value="用户临时地址-添加", notes="用户临时地址-添加")
   @PostMapping(value = "/add")
   public Result<?> add(@RequestBody PersonAddressTmp address) {
       return Result.OK(personAddressTmpService.add(address));
   }
}
