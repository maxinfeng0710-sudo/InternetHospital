package com.zeroy.huamei.hospital.hhzk.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.hhzk.DTO.HhzkUserDTO;
import com.zeroy.huamei.hospital.hhzk.entity.HhzkUser;
import com.zeroy.huamei.hospital.hhzk.service.HhzkUserService;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.query.QueryGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author MXF
 * @Email **********@**
 * @since 2023/7/20
 */
@RestController
@RequestMapping("/hhzkUserCheckState")
public class HhzkUserCheckStateController {


    @Autowired
    private HhzkUserService hhzkUserService;




    @AutoLog(value = "浩瀚众康官网后台修改用户状态")
    @ApiOperation(value = "浩瀚众康官网后台修改用户状态", notes = "浩瀚众康官网后台修改用户状态")
    @PostMapping
    public Result<?> updateUserState(@RequestBody HhzkUser hhzkUser) {

        hhzkUser.setState(hhzkUser.getState());
        hhzkUserService.isUserUpdateState(hhzkUser);
        return Result.OK();
    }


    @AutoLog(value = "浩瀚众康官网后台查询对应的账户状态")
    @ApiOperation(value = "浩瀚众康官网后台查询对应的账户状态", notes = "浩瀚众康官网后台查询对应的账户状态")
    @GetMapping("/listUserState")
    public Result<?> listUserState(HhzkUser user,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                   HttpServletRequest req) {
//        QueryWrapper<HhzkUser> queryWrapper = QueryGenerator.initQueryWrapper(user, req.getParameterMap());
        QueryWrapper<HhzkUser> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("created_time");
        Page<HhzkUser> page = new Page<>(pageNo, pageSize);
        IPage<HhzkUser> pageList = hhzkUserService.page(page, queryWrapper);
        IPage<HhzkUserDTO> result = new Page<>(pageList.getCurrent(), pageList.getSize(), pageList.getTotal());
        result.setRecords(pageList.getRecords().stream().map(HhzkUserDTO::new).collect(Collectors.toList()));
        return Result.OK(result);
    }


}
