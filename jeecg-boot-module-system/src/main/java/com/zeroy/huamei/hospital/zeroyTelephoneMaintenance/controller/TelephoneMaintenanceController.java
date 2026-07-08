package com.zeroy.huamei.hospital.zeroyTelephoneMaintenance.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.zeroyTelephoneMaintenance.entity.TelephoneMaintenance;
import com.zeroy.huamei.hospital.zeroyTelephoneMaintenance.service.ITelephoneMaintenanceService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.List;

/**
* @Description: 京东异常通知电话维护
* @Author: zeroy-cloud
* @Date:   2024-04-11
* @Version: V1.0
*/
@Api(tags="京东异常通知电话维护")
@RestController
@RequestMapping("/telephoneMaintenance/telephoneMaintenance")
@Slf4j
public class TelephoneMaintenanceController {
   @Autowired
   private ITelephoneMaintenanceService telephoneMaintenanceService;

   /**
    * 分页列表查询
    *
    * @param telephoneMaintenance
    * @param pageNo
    * @param pageSize
    * @param req
    * @return
    */
   @AutoLog(value = "电话维护-分页列表查询")
   @ApiOperation(value="电话维护-分页列表查询", notes="电话维护-分页列表查询")
   @GetMapping(value = "/list")
   public Result<?> queryPageList(TelephoneMaintenance telephoneMaintenance,
                                  @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                                  @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
                                  HttpServletRequest req) {
//       QueryWrapper<TelephoneMaintenance> queryWrapper = QueryGenerator.initQueryWrapper(telephoneMaintenance, req.getParameterMap());
       LambdaQueryWrapper<TelephoneMaintenance> queryWrapper = new LambdaQueryWrapper<TelephoneMaintenance>().orderByDesc(TelephoneMaintenance::getCreateTime);
       Page<TelephoneMaintenance> page = new Page<>(pageNo, pageSize);
       IPage<TelephoneMaintenance> pageList = telephoneMaintenanceService.page(page, queryWrapper);
       List<TelephoneMaintenance> list= pageList.getRecords();
       for(TelephoneMaintenance telephoneMaintenance1 : list){
           if(!StringUtils.isEmpty(telephoneMaintenance1.getMobile())){
               List<String> mobiles = Arrays.asList(telephoneMaintenance1.getMobile().split(","));
               telephoneMaintenance1.setMobiles(mobiles);
           }
           if(!StringUtils.isEmpty(telephoneMaintenance1.getType())){
               List<String> types = Arrays.asList(telephoneMaintenance1.getType().split(","));
               telephoneMaintenance1.setTypes(types);
           }
       }
       return Result.OK(pageList);
   }

   /**
    *   添加
    *
    * @param telephoneMaintenance
    * @return
    */
   @AutoLog(value = "电话维护-添加")
   @ApiOperation(value="电话维护-添加", notes="电话维护-添加")
   @PostMapping(value = "/add")
   public Result<?> add(@RequestBody TelephoneMaintenance telephoneMaintenance) {
       if(!StringUtils.isEmpty(telephoneMaintenance.getMobiles())){
           String mobiles = String.join(",", telephoneMaintenance.getMobiles());
           telephoneMaintenance.setMobile(mobiles);
       }
       if(!StringUtils.isEmpty(telephoneMaintenance.getTypes())){
           String types = String.join(",",  telephoneMaintenance.getTypes());
           telephoneMaintenance.setType(types);
       }
       telephoneMaintenanceService.save(telephoneMaintenance);
       return Result.OK("添加成功！");
   }

   /**
    *  编辑
    *
    * @param telephoneMaintenance
    * @return
    */
   @AutoLog(value = "电话维护-编辑")
   @ApiOperation(value="电话维护-编辑", notes="电话维护-编辑")
   @PutMapping(value = "/edit")
   public Result<?> edit(@RequestBody TelephoneMaintenance telephoneMaintenance) {
       if(!StringUtils.isEmpty(telephoneMaintenance.getMobiles())){
           String mobiles = String.join(",", telephoneMaintenance.getMobiles());
           telephoneMaintenance.setMobile(mobiles);
       }
       if(!StringUtils.isEmpty(telephoneMaintenance.getTypes())){
           String types = String.join(",",  telephoneMaintenance.getTypes());
           telephoneMaintenance.setType(types);
       }
       telephoneMaintenanceService.updateById(telephoneMaintenance);
       return Result.OK("编辑成功!");
   }


   /**
    * 通过id查询
    *
    * @param id
    * @return
    */
   @AutoLog(value = "电话维护-通过id查询")
   @ApiOperation(value="电话维护-通过id查询", notes="电话维护-通过id查询")
   @GetMapping(value = "/queryById")
   public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
       TelephoneMaintenance telephoneMaintenance = telephoneMaintenanceService.getById(id);
       if(telephoneMaintenance==null) {
           return Result.error("未找到对应数据");
       }
       return Result.OK(telephoneMaintenance);
   }



}
